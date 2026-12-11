package ru.ab.edu;

import ru.ab.edu.service.DBTaskManager;
import ru.ab.edu.service.TaskManager;

import org.apache.commons.io.output.WriterOutputStream;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.*;

public class TaskServer {
    private static final int MAX_CLIENTS = 50;
    private static final int PORT = 5050;



    static void handle(Socket client) {

        String worker = Thread.currentThread().getName();
        try (client) {
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    client.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(
                    client.getOutputStream(), StandardCharsets.UTF_8), true);
            client.setSoTimeout(30_000);
           // InputStream in = new BufferedInputStream(client.getInputStream());
          //  PrintWriter out = new PrintWriter(new OutputStreamWriter(
              //      client.getOutputStream(), StandardCharsets.UTF_8), true);
            System.out.println("A new client: " + client.getRemoteSocketAddress());
            String line;
            TaskManager tm = new DBTaskManager();

            OutputStream outputStream = WriterOutputStream.builder()
                    .setWriter(out)
                    .setCharset(StandardCharsets.UTF_8)
                    .get();
            PrintStream stream = new PrintStream(outputStream, true, StandardCharsets.UTF_8);

            while ((line = in.readLine()) != null) {
                String[] split = line.split(" ");
                if ("Exit".equals(line)) {
                    return;
                } else if ("showAll".equals(line)) {
                    tm.getListTasks(stream);
                } else if (line.startsWith("add")) {
                    tm.addTask(split[1], split[2], split[3], split[4]);
                } else if (line.startsWith("fdescr")) {
                    out.println(tm.findTask(split[1]));
                } else if (line.startsWith("fname")) {
                    out.println(tm.findTask(split[1]));
                } else if (line.startsWith("ch")) {
                    tm.updateTask(split[1], split[2], split[3], split[4]);
                } else if (line.startsWith("rm")) {
                    out.println(tm.removeTask(split[1]));
                } else if (line.equals("exit")) {
                    out.println("See ya");
                    break;
                } else {
                    out.println("I don't know what is: " + line);
                    out.println("See acceptable server commands above, smartass ;-)");
                }
            }
            System.out.println(worker + ": " + "Client has closed the connection");
        } catch (SocketTimeoutException e) {
            System.out.println(worker + ": " + "No requests for 30 sec, connection has been closed");
        } catch (Exception e) {
            // обрыв одного клиента (Connection reset) не должен ронять весь сервер
            System.out.println(worker + ": " + "Connection was dropped: " + e.getMessage());
        }
    }



    public static void main(String[] args) throws Exception {

       // ExecutorService pool = Executors.newFixedThreadPool(MAX_CLIENTS);
        ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();
        try (ServerSocket server = new ServerSocket(PORT, 50, InetAddress.getLoopbackAddress())) {
            System.out.println("Task manager server is listening " + server.getLocalSocketAddress());
            while (true) {
                Socket client = server.accept();   // главный поток только принимает
                pool.submit(() -> handle(client)); // диалог ведет поток из пула
            }
        } finally {
            pool.shutdown();
        }
/*
        int port = 5050;
        // Слушаем только 127.0.0.1: с других машин сервер недоступен
        try (ServerSocket server = new ServerSocket(port, 50, InetAddress.getLoopbackAddress())) {
            System.out.println("Task manager server is listening " + server.getLocalSocketAddress());
            while (true) {
                try (Socket client = server.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(
                             client.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter out = new PrintWriter(new OutputStreamWriter(
                             client.getOutputStream(), StandardCharsets.UTF_8), true)) {
                     client.setSoTimeout(30_000); // 30 sec to disconnect
                     System.out.println("A new client: " + client.getRemoteSocketAddress());
                    String line;
                    TaskManager tm = new DBTaskManager();

                    OutputStream outputStream = WriterOutputStream.builder()
                            .setWriter(out)
                            .setCharset(StandardCharsets.UTF_8)
                            .get();
                    PrintStream stream = new PrintStream(outputStream, true, StandardCharsets.UTF_8);

                    while ((line = in.readLine()) != null) {
                        String[] split = line.split(" ");
                        out.println("Received command: " + line);
                        if ("Exit".equals(line)) {
                            return;
                        } else if ("showAll".equals(line)) {
                            tm.getListTasks(stream);
                        } else if (line.startsWith("add")) {
                            tm.addTask(split[1], split[2], split[3], split[4]);
                        } else if (line.startsWith("fdescr")) {
                            out.println(tm.findTask(split[1]));
                        } else if (line.startsWith("fname")) {
                            out.println(tm.findTask(split[1]));
                        } else if (line.startsWith("ch")) {
                            tm.updateTask(split[1], split[2], split[3], split[4]);
                        } else if (line.startsWith("rm")) {
                            out.println(tm.removeTask(split[1]));
                        } else if (line.equals("exit")) {
                            out.println("See ya");
                            break;
                        } else {
                            out.println("I don't know what is: " + line);
                            out.println("See acceptable server commands above, smartass ;-)");
                        }
                    }
                    System.out.println("Client has closed the connection");
                } catch (SocketTimeoutException e) {
                    System.out.println("No requests for 30 sec, connection has been closed");
                } catch (IOException e) {
                    // обрыв одного клиента (Connection reset) не должен ронять весь сервер
                    System.out.println("Connection was dropped: " + e.getMessage());
                }
            }
        } */
    }
}