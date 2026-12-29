```mermaid
flowchart TD
    A["<b>进入考试详情</b>"]
    A --> B["查看已提交学生 → 选择一份"]
    B --> C["<b>逐题对比学生答案与正确答案</b>"]

    C --> D1["<b>单选 / 多选 / 判断</b><br/>系统自动比对"]
    C --> D2["<b>填空 / 主观题</b><br/>教师阅卷打分"]

    D1 --> E1["① 读取学生提交的选项序列"]
    E1 --> E2["② 与正确答案逐项比对"]
    E2 --> E3["③ 标记每题正确 / 错误"]
    E3 --> E4["④ 教师确认或调整分数"]

    D2 --> F1["教师逐题打分<br/>手动判定正误"]

    E4 --> G["<b>POST /teacher/course/exam/grade/{id}</b>"]
    F1 --> G

    G --> H["<b>批阅完成</b>"]

    H -.->|"继续下一份"| B

    style A fill:#1a237e,color:#fff,stroke:none
    style C fill:#fff,color:#1a237e,stroke:#1a237e
    style G fill:#1a237e,color:#fff,stroke:none
    style H fill:#2e7d32,color:#fff,stroke:none
    style B fill:#fff,color:#1a237e,stroke:#1a237e
    style D1 fill:#e8eaf6,color:#1a237e,stroke:#1a237e
    style D2 fill:#f5f0e6,color:#1a237e,stroke:#c9a96e
    style E1 fill:#e8eaf6,color:#1a237e,stroke:#1a237e
    style E2 fill:#e8eaf6,color:#1a237e,stroke:#1a237e
    style E3 fill:#e8eaf6,color:#1a237e,stroke:#1a237e
    style E4 fill:#1a237e,color:#fff,stroke:#1a237e
    style F1 fill:#f5f0e6,color:#1a237e,stroke:#c9a96e
```
