package edu_info0502_tp3;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler {
    final Socket socket;
    final ObjectOutputStream oos;
    final ObjectInputStream ois;
    String nickname;

    ClientHandler(Socket socket) throws IOException {
        this.socket = socket;
        this.oos = new ObjectOutputStream(socket.getOutputStream());
        this.oos.flush();
        this.ois = new ObjectInputStream(socket.getInputStream());
    }

    void sendMessage(BlackJackMessage msg) throws IOException {
        oos.reset();
        oos.writeObject(msg);
        oos.flush();
    }

    BlackJackMessage receiveMessage() throws IOException, ClassNotFoundException {
        return (BlackJackMessage) ois.readObject();
    }

    void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}
