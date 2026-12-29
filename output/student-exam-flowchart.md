```mermaid
flowchart TD
    A["<b>进入考试</b>"]
    A --> B{"考试状态？"}

    B -- "未开始" --> C["等待"]
    B -- "已结束" --> D["只读查看"]
    B -- "进行中" --> E["<b>答题页面激活</b><br/>倒计时启动 · 离开警告 · 五类题型渲染"]

    E --> F1["<b>手动提交</b><br/>点击提交按钮"]
    E --> F2["<b>自动提交</b><br/>倒计时流程"]

    F1 --> G1["表单校验 + 二次确认"]

    F2 --> G2["① startCountdown(endTime)"]
    G2 --> G3["② 每秒刷新 HH:MM:SS"]
    G3 --> G4["③ 最后 5 分钟红色预警"]
    G4 --> G5["④ 归零 → forceSubmit()"]

    G1 --> H["<b>POST /student/exam/submit</b>"]
    G5 --> H

    H --> I["校验: 考试存在 · 已开始 · 未超时 · 未重复"]
    I --> J["<b>提交完成</b>"]

    style A fill:#1a237e,color:#fff,stroke:none
    style E fill:#fff,color:#1a237e,stroke:#1a237e
    style H fill:#1a237e,color:#fff,stroke:none
    style J fill:#2e7d32,color:#fff,stroke:none
    style B fill:#fff,color:#1a237e,stroke:#1a237e
    style C fill:#f1f5f9,color:#64748b,stroke:#cbd5e1
    style D fill:#f1f5f9,color:#64748b,stroke:#cbd5e1
    style F1 fill:#fff,color:#1a237e,stroke:#1a237e
    style F2 fill:#f5f0e6,color:#c9a96e,stroke:#c9a96e
    style G1 fill:#f5f0e6,color:#1a237e,stroke:#c9a96e
    style G2 fill:#f5f0e6,color:#1a237e,stroke:#c9a96e
    style G3 fill:#f5f0e6,color:#1a237e,stroke:#c9a96e
    style G4 fill:#f5f0e6,color:#1a237e,stroke:#c9a96e
    style G5 fill:#c9a96e,color:#1a237e,stroke:#c9a96e
    style I fill:#f5f0e6,color:#1a237e,stroke:#c9a96e
```
