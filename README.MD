# RAG

## RAG 定义
检索增强生成（英语：Retrieval-augmented generation, RAG ) 是赋予生成式人工智能模型信息检索能力的技术。检索增强生成优化大型语言模型(LLM) 的交互方式，让模型根据指定的一组文件回应用户的查询，并使用这些信息增强模型从自身庞大的静态训练数据中提取的信息。检索增强生成技术促使大型语言模型能够使用特定领域或更新后的信息
> 参考：https://en.wikipedia.org/wiki/Retrieval-augmented_generation

RAG 通过几个主要步骤来帮助增强生成式 AI 输出：

检索和预处理：RAG 利用强大的搜索算法查询外部数据，例如网页、知识库和数据库。检索完毕后，相关信息会进行预处理，包括标记化、词干提取和停用词移除。
接地输出：经过预处理的检索到的信息接着会无缝整合到预训练的 LLM 中。此整合增强了 LLM 的上下文，使其能够更全面地理解主题。这种增强的上下文使 LLM 能够生成更精确、更翔实且更具吸引力的回答。 
> 参考：https://cloud.google.com/use-cases/retrieval-augmented-generation

## 为什么使用 RAG

通用大模型的缺点：

- 知识的局限性：大模型自身的知识完全源于训练数据，而现有的主流大模型（deepseek、文心一言、通义千问…）的训练集基本都是构建于网络公开的数据，对于一些实时性的、非公开的或私域的数据是没有
- 幻觉问题：所有的深度学习模型的底层原理都是基于数学概率，模型输出实质上是一系列数值运算，大模型也不例外，所以它经常会一本正经地胡说八道，尤其是在大模型自身不具备某一方面的知识或不擅长的任务场景
- 数据安全性：对于企业来说，数据安全至关重要，没有企业愿意承担数据泄露的风险，尤其是大公司，没有人将私域数据上传第三方平台进行训练会推理。这也导致完全依赖通用大模型自身能力的应用方案不得不在数据安全和效果方面进行取舍

而RAG是解决上述问题的有效方案

RAG 优势：
- RAG 通过外部知识来提高答案的准确性，有效地减少了虚假信息，使得产生的回答更加准确可信
- RAG 可以实时更新知识库，不需要重新花费时间重新训练大模型
- RAG 可以处理特定领域的知识，如法律、财务、医疗、教育等

## RAG 工作原理

> RAG = 检索增强（外部数据库） + LLM 提示生成

![rag](./assets/RAG_diagram.svg.png)


## 示例

> 调用云知识库，实现 RAG 检索增强，调用云大模型进行回答

- 文档向量化，建立知识库
使用阿里云百炼大模型
在百炼控制台，导入应用数据（内部知识库文档，比如 Java指南.pdf）,然后导入到知识库
![img](./assets/bailian_knowledge.jpg)

- 代码示例
```java
@RequestMapping("/rag-chat")
public String ragChat(String msg) {
    // 检索相关文档
    DocumentRetriever retriever = new DashScopeDocumentRetriever(dashscopeApi,
            DashScopeDocumentRetrieverOptions.builder()
                    .withIndexName("java知识")
                    .build()
    );
    List<Document> documents = retriever.retrieve(new Query(msg));

    // 将文档内容组合成上下文
    StringBuilder context = new StringBuilder();
    for (Document doc : documents) {
        context.append(doc.getContent()).append("\n");
    }

    // 结合文档上下文，调用 LLM 生成回答
    return chatClient.prompt()
            .user(msg)
            .system("基于以下文档内容回答用户问题：\n" + context.toString())
            .call()
            .content();
}
```
[ChatController](./src/main/java/eg/muc/rag/controller/ChatController.java)

- 测试
![img](./assets/rag_eg_test.jpg)

## 使用场景

- 智能私人助手
- 智能客服
- 企业内部知识库
- 法律、医疗、教育、金融助手等
- ...
