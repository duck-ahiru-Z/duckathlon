package duckathlon.client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import duckathlon.game.GameWorld;
import duckathlon.network.GameClient;

public class GamePanel extends JPanel {

    private GameWorld world;
    private InputHandler inputHandler;
    private Timer timer;
    // サーバーとの通信を管理する
    private final GameClient client;

    public GamePanel() {
        // 画面の基本設定
        setPreferredSize(new Dimension(960, 600));//画面の大きさ
        setBackground(new Color(190, 225, 245));//背景の色 現在は#BEE1F5
        setFocusable(true);

        // ゲームの状態を管理する
        world = new GameWorld();

        // キーボード操作を管理する
        inputHandler = new InputHandler();
        addKeyListener(inputHandler);

        // ゲームの更新処理 16ミリ秒ごとに処理を実施　約60回/秒
        timer = new Timer(16, new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                world.update(
                    inputHandler.isLeftPressed(),
                    inputHandler.isRightPressed(),
                    inputHandler.consumeJumpRequest(),
                    getWidth(),
                    getHeight()
                );

                // 最新の位置情報を通信側に渡す
                client.setMove(world.moveMessage());

                repaint();
            }
        });



        // サーバーとの通信を開始する
        client = new GameClient(world);

        addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    client.requestReady();
                }
            }
        });

        client.start();

        // ゲームの更新を開始する
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // ゲーム画面の描画
        world.draw(g2, getWidth(), getHeight());

        // 接続状況の表示
        g2.setColor(Color.BLACK);
        g2.drawString(client.getStatus(), 20, 135);
    }
}
