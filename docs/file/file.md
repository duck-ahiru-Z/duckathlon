src/duckathlon/client/ 画面・操作
ファイル	役割
DuckathlonClient.java	クライアントの起動
GameFrame.java	ゲームウィンドウ全体の管理
GamePanel.java	Java2Dによるゲーム画面の描画
InputHandler.java	キーボード入力の管理

src/duckathlon/game/ ゲーム本体
ファイル	役割
GameWorld.java	ゲーム全体の状態管理
Duck.java	あひるの位置・HP・スタミナ・行動
Course.java	コース・地形・スタート・ゴール
Obstacle.java	障害物の情報
CollisionDetector.java	衝突判定

src/duckathlon/server/ サーバ
ファイル	役割
DuckathlonServer.java	サーバの起動・接続受付
ClientHandler.java	個々のプレイヤーとの通信
GameRoom.java	最大5人の参加者・準備・対戦管理

src/duckathlon/network/ 通信
ファイル	役割
NetworkClient.java	サーバへの接続・送受信
Message.java	通信メッセージの生成・解析
MessageType.java	JOIN、MOVE、ACTIONなどの命令管理

src/duckathlon/common/ 共通処理
ファイル	役割
GameConstants.java	最大人数・HPなどの共通定数
PlayerInfo.java	プレイヤー番号・名前・準備状態
PlayerState.java	座標・HP・スタミナなどの状態情報