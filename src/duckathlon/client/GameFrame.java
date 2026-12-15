package duckathlon.client;

import javax.swing.*;
import java.awt.*;

public class GameFrame extends JFrame {

    private GamePanel gamePanel;

    public GameFrame() {
        // ウィンドウの基本設定
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("ダックアスロン - duckathlon -");//タイトル
        setSize(960, 600);//画面の大きさ
        setLocationRelativeTo(null);//中央に

        // ゲーム画面を作成する
        gamePanel = new GamePanel();

        // フレームのペインを取得する
        Container c = getContentPane();

        // ゲーム画面を配置する
        c.add(gamePanel, BorderLayout.CENTER);
    }
}
