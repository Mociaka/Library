package org.example.paymentprovider.sheduler;

import org.example.paymentprovider.Clients.MonoAPIClient;
import org.example.paymentprovider.Clients.PaymentCallbackClient;
import org.example.paymentprovider.DTO.MonoStatementDto;
import org.example.paymentprovider.etc.Mapper;
import org.example.paymentprovider.models.MonoStatement;
import org.example.paymentprovider.models.Transaction;
import org.example.paymentprovider.models.TransactionStatus;
import org.example.paymentprovider.security.JwtSigner;
import org.example.paymentprovider.services.KafkaProducer;
import org.example.paymentprovider.services.MonoStatementService;
import org.example.paymentprovider.services.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;

@Component
public class MonoScheduler {

    private final MonoAPIClient monoAPIClient;
    private final MonoStatementService monoStatementService;
    private final TransactionService transactionService;
    private final PaymentCallbackClient paymentCallbackClient;
    private final JwtSigner jwtSigner;
    private final KafkaProducer kafkaProducer;

    @Autowired
    public MonoScheduler(MonoAPIClient monoAPIClient, MonoStatementService monoStatementService, TransactionService transactionService, PaymentCallbackClient paymentCallbackClient, JwtSigner jwtSigner, KafkaProducer kafkaProducer) {
        this.monoAPIClient = monoAPIClient;
        this.monoStatementService = monoStatementService;
        this.transactionService = transactionService;
        this.paymentCallbackClient = paymentCallbackClient;
        this.jwtSigner = jwtSigner;
        this.kafkaProducer = kafkaProducer;
    }

    @Scheduled(fixedRate = 60_000)
    public void checkMono() {
        List<MonoStatementDto> dtoList =
                monoAPIClient.getStatements(
                        new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000).toInstant(),
                        new Date().toInstant()
                );
        List<MonoStatementDto> tiList = new LinkedList<>();

        for (var statementDto : dtoList) {

            if (statementDto == null ||
                    statementDto.comment() == null ||
                    !statementDto.comment().startsWith("ti-")) {
                continue;
            }

            tiList.add(statementDto);

        }
        monoStatementService.saveAll(tiList);

        List<MonoStatement> monoStatementList = monoStatementService.getAll();

        for (MonoStatement monoStatement : monoStatementList) {

            if (monoStatement != null && monoStatement.getComment() != null) {
                Transaction transaction = transactionService.getTransactionByCommentTransactionId(monoStatement.getComment());

                if (TransactionStatus.SUCCESS.equals(transaction.getTransactionStatus())) {
                    continue;
                }
                if (monoStatement.getAmount() != null &&
                        monoStatement.getAmount() > 0 &&
                        monoStatement.getAmount() >= transaction.getAmount()) {

                    transaction.setTransactionStatus(TransactionStatus.CALLBACK_SENT);
                    transactionService.update(transaction);


//                    paymentCallbackClient.callBackByURL(
//                            transaction.getCallbackUrl(),
//                            Mapper.transactionToCallbackTransactionResponse(
//                                    transaction,
//                                    jwtSigner.sign(transaction.getId() + "|" + transaction.getAmount() + "|" + transaction.getTransactionStatus())
//                            )
//                    );
                    kafkaProducer.send(Mapper.transactionToCallbackTransactionResponse(
                                    transaction,
                                    jwtSigner.sign(transaction.getId() + "|" + transaction.getAmount() + "|" + transaction.getTransactionStatus())
                            ));

                    transaction.setTransactionStatus(TransactionStatus.SUCCESS);
                    transactionService.update(transaction);

                    monoStatementService.delete(monoStatement.getId());
                }
            }


        }

    }
}