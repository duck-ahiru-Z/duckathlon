

\# Network Protocol



ダックアスロンのネットワーク通信仕様。



\## Connection



TCP Socketを使用する。



\## Messages



| Message | Direction | Purpose |

|---|---|---|

| JOIN | Client → Server | 参加申請 |

| WELCOME | Server → Client | 参加受付 |

| READY | Client → Server | 準備完了 |

| START | Server → Client | ゲーム開始 |

| MOVE | Client → Server | プレイヤー移動 |

| ACTION | Client → Server | 攻撃・防御など |

| HIT | Client → Server | 攻撃判定の通知 |

| DAMAGE | Server → Client | ダメージ通知 |

| RESPAWN | Server → Client | 復活通知 |

| FINISH | Client → Server | ゴール通知 |

| RESULT | Server → Client | 順位・結果通知 |



※詳細な書式や送信条件は実装に合わせて更新する。



