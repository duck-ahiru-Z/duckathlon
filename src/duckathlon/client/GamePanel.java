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

            boolean running = client.isRunning();
            boolean jump = inputHandler.consumeJumpRequest();

            world.update(
                running && inputHandler.isLeftPressed(),
                running && inputHandler.isRightPressed(),
                running && jump,
                getWidth(),
                getHeight()
            );

            if (running) {
                client.setMove(world.moveMessage());
            }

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

        // レース中の経過時間
        if (client.isRunning()) {

            long ms = client.getElapsedMillis();

            String time = String.format(
                "%02d:%02d.%02d",
                ms / 60000,
                ms / 1000 % 60,
                ms / 10 % 100
            );

            g2.setFont(
                new Font("Monospaced", Font.BOLD, 24)
            );

            int width = g2.getFontMetrics().stringWidth(time);

            g2.drawString(
                time,
                (getWidth() - width) / 2,
                40
            );
        }

        // コースの進捗ゲージ
        int left = getWidth() / 2 - 100;

        g2.setColor(Color.WHITE);
        g2.fillRect(left, 50, 200, 8);

        g2.setColor(new Color(0xF18B00));
        g2.fillRect(
            left, 50,
            world.getProgress() * 2, 8
        );

        g2.setColor(Color.BLACK);
        g2.drawRect(left, 50, 200, 8);

        // 待機中の案内を表示する
        g2.setFont(new Font("SansSerif", Font.BOLD, 28));

        String guide = client.getGuide();

        int x = (getWidth()
                - g2.getFontMetrics().stringWidth(guide)) / 2;

        g2.drawString(guide, x, 220);


        // ゴールしたプレイヤーの結果を表示する
        String results = client.getResults();

        if (!results.isEmpty()) {

            g2.setFont(
                new Font("SansSerif", Font.BOLD, 16)
            );

            int y = 35;

            for (String row : results.split("\n")) {

                g2.drawString(
                    row,
                    getWidth() - 200,
                    y
                );

                y += 24;
            }
        }
    }
}
