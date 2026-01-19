package ro.pub.cs.systems.eim.practicaltest02v4.network;

import android.util.Log;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import android.widget.Toast;

import ro.pub.cs.systems.eim.practicaltest02v4.Constants;
import ro.pub.cs.systems.eim.practicaltest02v4.Utilities;


public class ClientThread extends Thread{

    private final String address;
    private final int port;
    private final String word;
    private final TextView autocompleteTextView;

    private Socket socket;

    public ClientThread(String address, int port, String word, TextView autocompleteTextView) {
        this.address = address;
        this.port = port;
        this.word = word;
        this.autocompleteTextView = autocompleteTextView;
    }

    @Override
    public void run() {
        try {
            socket = new Socket(address, port);
            BufferedReader bufferedReader = Utilities.getReader(socket);
            PrintWriter printWriter = Utilities.getWriter(socket);
            printWriter.println(word);
            printWriter.flush();
            String autocompleteInformation;
            while ((autocompleteInformation = bufferedReader.readLine()) != null) {
                final String finalizedInformation = autocompleteInformation;
                autocompleteTextView.post(() -> {
                    autocompleteTextView.setText(finalizedInformation);
                    Toast.makeText(
                            autocompleteTextView.getContext(),
                            finalizedInformation,
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        } catch (IOException ioException) {
            Log.e(Constants.TAG, "[CLIENT THREAD] An exception has occurred: " + ioException.getMessage());
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException ioException) {
                    Log.e(Constants.TAG, "[CLIENT THREAD] An exception has occurred: " + ioException.getMessage());
                }
            }
        }
    }
}
