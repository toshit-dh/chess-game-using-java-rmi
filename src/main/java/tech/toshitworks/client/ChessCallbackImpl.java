package tech.toshitworks.client;

import tech.toshitworks.common.ChessCallback;
import tech.toshitworks.common.GameState;
import tech.toshitworks.client.gui.GameWindow;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ChessCallbackImpl extends UnicastRemoteObject
                                implements ChessCallback {

    // volatile so changes visible across threads
    protected volatile GameWindow gameWindow;

    public ChessCallbackImpl() throws RemoteException {
        super();
    }

    public void setGameWindow(GameWindow window) {
        this.gameWindow = window;
        System.out.println("[Callback] GameWindow set: " + (window != null));
    }

    @Override
    public void onMoveMade(GameState newState) throws RemoteException {
        System.out.println("[Callback] onMoveMade — gameWindow null? "
                           + (gameWindow == null));
        if (gameWindow != null)
            gameWindow.updateBoard(newState);
    }

    @Override
    public void onGameOver(String result) throws RemoteException {
        System.out.println("[Callback] onGameOver: " + result);
        if (gameWindow != null)
            gameWindow.showGameOver(result);
    }

    @Override
    public void onOpponentJoined(String opponentName) throws RemoteException {
        System.out.println("[Callback] onOpponentJoined: " + opponentName);
        // overridden in ChessClient
    }
}