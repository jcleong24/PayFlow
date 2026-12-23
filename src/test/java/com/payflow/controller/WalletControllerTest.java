package com.payflow.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.payflow.dto.WalletResponse;
import com.payflow.exception.GlobalExceptionHandler;
import com.payflow.service.TransferService;
import com.payflow.service.WalletService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        WalletController.class,
        TransferController.class
})
@Import(GlobalExceptionHandler.class)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WalletService walletService;

    @MockBean
    private TransferService transferService;

    @Test
    void shouldReturnCreatedWhenDepositRequestIsValid() throws Exception {
        mockMvc.perform(post("/api/wallets/deposit")
                .param("walletId", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "amount": 25.00,
                          "reference": "CTRL-DEP-001"
                        }
                        """))
                .andExpect(status().isCreated());

        verify(walletService).deposit(eq(1L), any());
    }

    @Test
    void shouldReturnBadRequestWhenDepositAmountIsNotPositive() throws Exception {
        mockMvc.perform(post("/api/wallets/deposit")
                .param("walletId", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "amount": 0,
                          "reference": "CTRL-DEP-002"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verify(walletService, never()).deposit(eq(1L), any());
    }

    @Test
    void shouldReturnCreatedWhenTransferRequestIsValid() throws Exception {
        mockMvc.perform(post("/api/transfers")
                .param("senderWalletId", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "receiverWalletId": 2,
                          "amount": 30.00,
                          "reference": "CTRL-TRF-001"
                        }
                        """))
                .andExpect(status().isCreated());

        verify(transferService).transfer(eq(1L), any());
    }

    @Test
    void shouldReturnBadRequestWhenTransferAmountIsNotPositive() throws Exception {
        mockMvc.perform(post("/api/transfers")
                .param("senderWalletId", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "receiverWalletId": 2,
                          "amount": -1.00,
                          "reference": "CTRL-TRF-002"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verify(transferService, never()).transfer(eq(1L), any());
    }
}
