
@echo off

call :makeClass src\duckathlon\client\DuckathlonClient.java duckathlon.client DuckathlonClient
call :makeClass src\duckathlon\client\GameFrame.java duckathlon.client GameFrame
call :makeClass src\duckathlon\client\GamePanel.java duckathlon.client GamePanel
call :makeClass src\duckathlon\client\InputHandler.java duckathlon.client InputHandler

call :makeClass src\duckathlon\game\GameWorld.java duckathlon.game GameWorld
call :makeClass src\duckathlon\game\Duck.java duckathlon.game Duck
call :makeClass src\duckathlon\game\Course.java duckathlon.game Course
call :makeClass src\duckathlon\game\Obstacle.java duckathlon.game Obstacle
call :makeClass src\duckathlon\game\CollisionDetector.java duckathlon.game CollisionDetector

call :makeClass src\duckathlon\server\DuckathlonServer.java duckathlon.server DuckathlonServer
call :makeClass src\duckathlon\server\ClientHandler.java duckathlon.server ClientHandler
call :makeClass src\duckathlon\server\GameRoom.java duckathlon.server GameRoom

call :makeClass src\duckathlon\network\NetworkClient.java duckathlon.network NetworkClient
call :makeClass src\duckathlon\network\Message.java duckathlon.network Message

call :makeClass src\duckathlon\common\GameConstants.java duckathlon.common GameConstants
call :makeClass src\duckathlon\common\PlayerInfo.java duckathlon.common PlayerInfo
call :makeClass src\duckathlon\common\PlayerState.java duckathlon.common PlayerState

(
echo package duckathlon.network;
echo.
echo public enum MessageType {
echo     JOIN,
echo     WELCOME,
echo     READY,
echo     START,
echo     MOVE,
echo     ACTION,
echo     HIT,
echo     DAMAGE,
echo     RESPAWN,
echo     FINISH,
echo     RESULT
echo }
) > src\duckathlon\network\MessageType.java

echo.
echo Javaファイルの作成が完了しました。
pause
exit /b

:makeClass
(
echo package %~2;
echo.
echo public class %~3 {
echo }
) > "%~1"
exit /b
