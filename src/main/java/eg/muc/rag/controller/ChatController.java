package eg.muc.rag.controller;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetriever;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetrieverOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * RAG (检索增强生成) 聊天控制器
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    private static final String DEFAULT_PROMPT = "你是一个博学的智能聊天助手，请根据用户提问回答！";
    private final ChatClient chatClient;
    private final DashScopeApi dashscopeApi;

    public ChatController(ChatClient.Builder chatClientBuilder, DashScopeApi dashscopeApi) {
        this.chatClient = chatClientBuilder
                .defaultSystem(DEFAULT_PROMPT)
                // 实现 Chat Memory 的 Advisor
                // 在使用 Chat Memory 时，需要指定对话 ID，以便 Spring AI 处理上下文。
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(new InMemoryChatMemory())
                )
                // 实现 Logger 的 Advisor
                .defaultAdvisors(
                        new SimpleLoggerAdvisor()
                )
                // 设置 ChatClient 中 ChatModel 的 Options 参数
                .defaultOptions(
                        DashScopeChatOptions.builder()
                                .withTopP(0.7)
                                .build()
                )
                .build();
        this.dashscopeApi = dashscopeApi;
    }

    /**
     * 处理用户消息
     * @param msg
     * @return
     */
    @RequestMapping("/msg")
    public String msg(String msg) {
        return chatClient.prompt().user("你好，" + msg).call().content();
    }

    /**
     * 检索云知识库文档
     * @param msg
     * @return
     */
    @RequestMapping("/rag-docs")
    public List<Document> rag(String msg) {
        // 调用知识库，生成 文档
        DocumentRetriever retriever = new DashScopeDocumentRetriever(dashscopeApi,
                DashScopeDocumentRetrieverOptions.builder()
                        .withIndexName("java知识")
                        .build()
        );
        return retriever.retrieve(new Query(msg));
    }

    /**
     * 检索云知识库文档并生成回答
     * @param msg
     * @return
     */
    @RequestMapping("/rag-chat")
    public Flux<String> ragChat(String msg) {
        // 1. 检索相关文档
        DocumentRetriever retriever = new DashScopeDocumentRetriever(dashscopeApi,
                DashScopeDocumentRetrieverOptions.builder()
                        .withIndexName("java知识")
                        .build()
        );
        List<Document> documents = retriever.retrieve(new Query(msg));

        // 2. 将文档内容组合成上下文
        StringBuilder context = new StringBuilder();
        for (Document doc : documents) {
            context.append(doc.getContent()).append("\n");
        }

        // 3. 使用 ChatClient 结合文档上下文生成回答
        return chatClient.prompt()
                .user(msg)
                .system("基于以下文档内容回答用户问题：\n" + context.toString())
                .stream()
                .content();
    }

}
