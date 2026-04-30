package org.example.paymentprovider.services;

import org.example.paymentprovider.DTO.MonoStatementDto;
import org.example.paymentprovider.etc.Mapper;
import org.example.paymentprovider.models.MonoStatement;
import org.example.paymentprovider.repo.MonoStatementRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;



@Service
public class MonoStatementService {
    private final MonoStatementRepo monoStatementRepo;

    @Autowired
    public MonoStatementService(MonoStatementRepo monoStatementRepo) {
        this.monoStatementRepo = monoStatementRepo;
    }
    @Transactional
    public void create(MonoStatement monoStatement) {
        if(monoStatementRepo.existsById(monoStatement.getId())) {
            return ;
        }
        monoStatementRepo.create(
                monoStatement.getId()
                ,monoStatement.getTime()
                ,monoStatement.getDescription()
                , monoStatement.getAmount()
                , monoStatement.getBalance()
                , monoStatement.getCounterName()
                , monoStatement.getComment()
                , monoStatement.getReceiptId()
        );
    }
    public void save(MonoStatement monoStatement) {
        monoStatementRepo.save(monoStatement);
    }

    public List<MonoStatement> getByComment(String comment) {
        return monoStatementRepo.getByComment(comment);
    }

    public List<MonoStatement> getAll() {
        return monoStatementRepo.findAll();
    }

    public void saveAll(List<MonoStatementDto> dtoList) {
        monoStatementRepo.saveAll(
                dtoList.stream().map(Mapper::DTOtoMonoStatement).toList()
        );

    }

    public void delete(String id) {
        monoStatementRepo.deleteById(id);
    }
}