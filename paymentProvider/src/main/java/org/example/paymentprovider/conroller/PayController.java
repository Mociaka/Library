package org.example.paymentprovider.conroller;

import org.example.paymentprovider.models.Transaction;
import org.example.paymentprovider.models.TransactionStatus;
import org.example.paymentprovider.services.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/api/payment")
public class PayController {
    private final TransactionService transactionService;

    @Autowired
    public PayController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/pay")
    public String pay(@RequestParam Long id,
//                      @RequestParam Long amount,
//                      @RequestParam String commentTransactionId,
                      Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("id", id);


        Transaction transaction = transactionService.getTransactionById(id);
        if ( transaction.getTransactionStatus().equals(TransactionStatus.CALLBACK_SENT) || transaction.getTransactionStatus().equals(TransactionStatus.SUCCESS)) {
            return "redirect:" + transaction.getReturnUrl();
        }
        model.addAttribute("status", transaction.getTransactionStatus());
        model.addAttribute("amount", transaction.getAmount() /100);
        model.addAttribute("commentTransactionId", transaction.getCommentTransactionId());

        return "pay";
    }
}
