```mermaid
flowchart TD
    A["<b>教师点击统计</b>"]
    A --> B["GET /teacher/course/exam/statistics/{examId}"]
    B --> C["<b>① 获取所有提交记录</b>"]
    C --> D["<b>② 加载题目与正确答案</b>"]
    D --> E["<b>③ 初始化统计结构</b><br/>每题 errorCount=0, 选项分布归零"]

    E --> F{"<b>④ 遍历每份提交</b>"}

    F --> G{"<b>⑤ 遍历提交详情</b><br/>逐题比对答案"}

    G --> H["比对学生答案与正确答案"]
    H --> I["答案错误 → errorCount + 1"]
    I --> J["选择题 → 累加选项分布"]

    J --> K{"还有更多提交？"}
    K -- "是" --> F
    K -- "否" --> L["<b>⑥ 返回统计结果</b><br/>每题错误率 + 选项分布"]

    style A fill:#1a237e,color:#fff,stroke:none
    style B fill:#1a237e,color:#fff,stroke:none
    style C fill:#fff,color:#1a237e,stroke:#1a237e
    style D fill:#fff,color:#1a237e,stroke:#1a237e
    style E fill:#fff,color:#1a237e,stroke:#1a237e
    style F fill:#f5f0e6,color:#1a237e,stroke:#c9a96e
    style G fill:#f5f0e6,color:#1a237e,stroke:#c9a96e
    style H fill:#e8eaf6,color:#1a237e,stroke:#1a237e
    style I fill:#e8eaf6,color:#1a237e,stroke:#1a237e
    style J fill:#e8eaf6,color:#1a237e,stroke:#1a237e
    style L fill:#2e7d32,color:#fff,stroke:none
```
