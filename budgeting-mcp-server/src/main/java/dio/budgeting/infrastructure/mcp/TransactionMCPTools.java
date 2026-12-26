package dio.budgeting.infrastructure.mcp;

import dio.budgeting.application.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransactionMCPTools {

    private final PersistTransactionUseCase persistTransactionUseCase;
    private final ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;

    public TransactionMCPTools(PersistTransactionUseCase persistTransactionUseCase,
                               ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase) {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.listTransactionsByCategoryUseCase = listTransactionsByCategoryUseCase;
    }

    @McpTool(name = "persist-transaction", description = "Persiste uma nova transação financeira")
    public TransactionOutput persistTransaction(
            @McpToolParam(description = "Descrição do gasto", required = true) String description,
            @McpToolParam(description = "Valor do gasto (em centavos)", required = true) long amount,
            @McpToolParam(description = "Categoria da transação (GROCERIES, PHARMA, AUTO)", required = true) Category category) {
        return persistTransactionUseCase.execute(new PersistTransactionInput(description, amount, category));
    }

    @McpTool(name = "list-transactions-by-category", description = "Lista transações financeiras por categoria")
    public List<TransactionOutput> listTransactionsByCategory(
            @McpToolParam(description = "Categoria de uma transação (GROCERIES, PHARMA, AUTO)", required = true) Category category) {
        return listTransactionsByCategoryUseCase.execute(category);
    }
}