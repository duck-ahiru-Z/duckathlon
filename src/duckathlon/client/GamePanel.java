package duckathlon.client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import duckathlon.game.GameWorld;

public class GamePanel extends JPanel {

    private GameWorld world;
    private InputHandler inputHandler;
    private Timer timer;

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
                repaint();
            }
        });

        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        world.draw(g2, getWidth(), getHeight());
    }
}
