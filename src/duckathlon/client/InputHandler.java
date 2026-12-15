package duckathlon.client;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class InputHandler implements KeyListener {

    //キーノ状態を保存する　押している間はtrue話したらfalseになる
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean jumpPressed;
    private boolean jumpRequest;

    // キーが押されたとき
    @Override
    public void keyPressed(KeyEvent e) {

        int key = e.getKeyCode();

        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) {
            leftPressed = true;
        }

        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) {
            rightPressed = true;
        }

        if (key == KeyEvent.VK_W ||
            key == KeyEvent.VK_UP ||
            key == KeyEvent.VK_SPACE) {

            //ジャンプは押した瞬間だけなので特殊
            if (!jumpPressed) {
                jumpRequest = true;
            }

            jumpPressed = true;
        }
    }

    // キーが離されたとき
    @Override
    public void keyReleased(KeyEvent e) {

        int key = e.getKeyCode();

        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) {
            leftPressed = false;
        }

        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) {
            rightPressed = false;
        }

        if (key == KeyEvent.VK_W ||
            key == KeyEvent.VK_UP ||
            key == KeyEvent.VK_SPACE) {

            jumpPressed = false;
        }
    }

    // キー入力された文字を受け取る
    @Override
    public void keyTyped(KeyEvent e) {
    }

    public boolean isLeftPressed() {
        return leftPressed;
    }

    public boolean isRightPressed() {
        return rightPressed;
    }

    public boolean consumeJumpRequest() {
        boolean result = jumpRequest;
        jumpRequest = false;
        return result;
    }
}
