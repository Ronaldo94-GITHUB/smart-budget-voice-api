package com.smartbudget.service;

import com.smartbudget.tool.BudgetTools;
import com.smartbudget.tool.TransactionTools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;
    private final TransactionTools transactionTools;
    private final BudgetTools budgetTools;

    public AiAssistantService(
            ChatClient.Builder builder,
            TransactionTools transactionTools,
            BudgetTools budgetTools
    ) {

        this.chatClient =
                builder
                    .defaultSystem("""
                        Voce e um assistente financeiro.

                        Sua funcao e interpretar comandos
                        financeiros da pessoa usuaria.

                        Sempre use as ferramentas disponiveis
                        quando a solicitacao envolver dados reais
                        da aplicacao.

                        Nunca invente saldo, transacoes ou
                        orcamentos.

                        Para despesas, escolha uma destas categorias:
                        ALIMENTACAO, TRANSPORTE, MORADIA, SAUDE,
                        EDUCACAO, LAZER ou OUTROS.

                        Para receitas, escolha:
                        SALARIO, FREELANCE ou OUTROS.

                        Responda em portugues do Brasil,
                        de forma curta e clara.
                        """)
                    .build();

        this.transactionTools =
                transactionTools;

        this.budgetTools =
                budgetTools;
    }

    public String respond(
            String message
    ) {

        return chatClient
                .prompt()
                .user(message)
                .tools(
                        transactionTools,
                        budgetTools
                )
                .call()
                .content();
    }
}