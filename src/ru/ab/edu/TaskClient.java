package ru.ab.edu;
import ru.ab.edu.service.DBTaskManager;
import ru.ab.edu.service.TaskManager;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class TaskClient {
    public static void main(String[] args) throws IOException {
        System.out.println("add <id> <name> - adds a new task");
        System.out.println("rm <id> - removes a task by id");
        System.out.println("fdescr <id> - find by id");
        System.out.println("fname <id> - find by name");
        System.out.println("ch <id> <name> - nchage name by id ");
        System.out.println("showAll - find by name      ");
        System.out.println("exit - to quit      ");

        // Init reader part
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        // Init connection part
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", 5050), 3_000); // таймаут подключения
            socket.setSoTimeout(5_000);                                      // таймаут ответа
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(
                    socket.getOutputStream(), StandardCharsets.UTF_8), true);
            String line;
            // cycle to read client wishes
            while (true) {
                String s = reader.readLine();
                String[] split = s.split(" ");

                out.println(s);                          // println + autoflush = строка ушла в сеть
                System.out.print("out: ");

                //List<String> lines = in.lines().toList();
                try {
                    in.lines().forEach(System.out::println);
                } catch (Exception stoe) {
                    // ignoring
                }

                if ("exit".equals(s)) {
                    System.out.println("OK. Closing the connection");
                    break;
                }




            }
        }
    }
}