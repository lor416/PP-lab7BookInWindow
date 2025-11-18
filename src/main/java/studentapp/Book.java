package studentapp;

import java.io.*;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
public class Book {
    private String name1;
    private String name2;
    private String name3;
    private int curse;
    private int group;
    private List <WriteMark> markList;

    public Book() {
        this.markList = new ArrayList<WriteMark>();
    }
    public static class WriteMark{
        private int numSession;
        private String subject;
        private int mark;
        private String type;
        public WriteMark() {}


        public WriteMark(int numSession, String subject, int mark, String type){
            this.numSession = numSession;
            this.subject = subject;
            this.mark = mark;
            this.type = type;
        }
        public int getNumSession(){
            return numSession;
        }
        public String getSubject(){
            return subject;
        }
        public int getMark() {
            return mark;
        }
        public String getType() {
            return type;
        }






    }
    public static void saveAllToJson(List<Book> students, String filename) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);

            File file = new File(filename);
            mapper.writeValue(file, students);

            System.out.println("Все студенты сохранены в файл: " + filename);
        } catch (Exception e) {
            System.err.println("Ошибка при сохранении в JSON: " + e.getMessage());
        }
    }
    public static List<Book> loadAllFromJson(String filename) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            File file = new File(filename);
            List<Book> students = mapper.readValue(file,
                    mapper.getTypeFactory().constructCollectionType(List.class, Book.class));

            System.out.println("Студенты загружены из файла: " + filename);
            return students;
        } catch (Exception e) {
            System.err.println("Ошибка при чтении из JSON: " + e.getMessage());
            return new ArrayList<Book>();
        }
    }
    public Book(String name1, int curse, int group){
        this.name1 = name1;
        this.curse = curse;
        this.group = group;
        this.markList = new ArrayList<>();
    }
    public void addList(int numSession, String subject, int mark, String type){
        WriteMark list = new WriteMark(numSession, subject, mark, type);
        markList.add(list);
    }
    public int isGood(){
        if(markList.isEmpty())
            return 0;

        for(WriteMark mark : markList){
            if(mark.mark == -1){
                if ("незачет".equals(mark.type)) {
                    return 2;  // 2 -- двоечник
                }
            }
            else {
                if (mark.mark < 4) {
                    return 2;  // 2 -- двоечник
                }
                if (mark.mark < 9) {
                    return 0; // 0 -- не отличник, не двоечник
                }
            }
        }
        return 1; // 1 -- отличник (все оценки >= 9)
    }
    public double calculateAverageMark() {
        if (markList.isEmpty()) {
            return 0.0;
        }

        int sum = 0;
        int count = 0;
        for (WriteMark mark : markList) {
            if(mark.mark!= -1){
                sum += mark.mark;
                count ++;
            }
        }
        if (count == 0) {
            return -1; // Если все оценки - зачеты
        }

        return (double) sum / count;
    }
    public void calculateAndWriteSessionAverages(PrintWriter writer) {
        for (int session = 1; session <= 9; session++) {
            boolean hasSessionData = false;
            int sum = 0;
            int count = 0;

            for (WriteMark mark : markList) {
                if (mark.getNumSession() == session) {
                    hasSessionData = true;
                    if (mark.getMark() != -1) {
                        sum += mark.getMark();
                        count++;
                    }
                }
            }
            if (hasSessionData) {
                if (count > 0) {
                    double average = (double) sum / count;
                    writer.printf("Средний балл за сессию %d: %.2f\n", session, average);
                } else {
                    writer.printf("Средний балл за сессию %d: не может быть подсчитан (только зачеты)\n", session);
                }
            }
        }
    }





    public static List<Book> readFromFile(String inputFile) throws IOException {
        List<Book> allBooks = new ArrayList<>();
        try(BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            Book nowBook = null;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                lineNum++;
                if (line.isEmpty()) continue;

                if (line.startsWith("Студент:")) {
                    String[] parts = line.split(",");
                    if (parts.length < 3) {
                        System.err.println("Ошибка в строке " + lineNum + ": недостаточно данных");
                        continue;
                    }

                    String fioPart = parts[0].replace("Студент:", "").trim();
                    String[] FIO = fioPart.split(" ");

                    // Исправление: правильно разбираем ФИО
                    String name1 = (FIO.length > 0) ? FIO[0] : "";
                    String name2 = (FIO.length > 1) ? FIO[1] : "";
                    String name3 = (FIO.length > 2) ? FIO[2] : "";

                    try {
                        int curse = Integer.parseInt(parts[1].replace("курс", "").trim());
                        int group = Integer.parseInt(parts[2].replace("группа", "").trim());

                        if (curse < 1 || curse > 10) {
                            System.err.println("Ошибка в строке " + lineNum + ": некорректный курс: " + curse);
                            continue;
                        }
                        if (group < 1) {
                            System.err.println("Ошибка в строке " + lineNum + ": некорректная группа: " + group);
                            continue;
                        }

                        // Создаем студента и устанавливаем все поля
                        nowBook = new Book();
                        nowBook.setName1(name1);
                        nowBook.setName2(name2);
                        nowBook.setName3(name3);
                        nowBook.setCurse(curse);
                        nowBook.setGroup(group);
                        allBooks.add(nowBook);

                        System.out.println("Добавлен студент: " + name1 + " " + name2 + " " + name3);

                    } catch (NumberFormatException e) {
                        System.err.println("Ошибка в строке " + lineNum + ": некорректные числовые данные");
                    }

                } else if (nowBook != null && line.contains("сессия")) {
                    String[] parts = line.split(",");
                    if (parts.length < 3) {
                        System.err.println("Ошибка в строке " + lineNum + ": недостаточно данных для сессии");
                        continue;
                    }

                    try {
                        int numSession = Integer.parseInt(parts[0].replace("сессия", "").trim());
                        if (numSession < 1 || numSession > 20) {
                            System.err.println("Ошибка в строке " + lineNum + ": некорректный номер сессии: " + numSession);
                            continue;
                        }
                        String subject = parts[1].trim();
                        if (subject.isEmpty()) {
                            System.err.println("Ошибка в строке " + lineNum + ": пустое название предмета");
                            continue;
                        }

                        String word = parts[2].trim();
                        if(word.length() > 3) {
                            String type = word;
                            if (!type.equals("зачет") && !type.equals("незачет")) {
                                System.err.println("Ошибка в строке " + lineNum + ": некорректный тип зачета: " + type);
                                continue;
                            }
                            int mark = -1;
                            nowBook.addList(numSession, subject, mark, type);
                        } else {
                            int mark = Integer.parseInt(word);
                            if (mark < 0 || mark > 10) {
                                System.err.println("Ошибка в строке " + lineNum + ": некорректная оценка: " + mark);
                                continue;
                            }
                            String type = "";
                            nowBook.addList(numSession, subject, mark, type);
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Ошибка в строке " + lineNum + ": некорректные числовые данные для сессии");
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
            throw e; // Пробрасываем исключение дальше
        }

        System.out.println("Всего загружено студентов: " + allBooks.size());
        return allBooks;
    }

    public static class AverageMarkComparator implements Comparator<Book> {
        @Override
        public int compare(Book book1, Book book2) {
            return Double.compare(book1.calculateAverageMark(), book2.calculateAverageMark()); // по возрастанию
        }
    }
    public static void writeStudentsToFile(List<Book> allBooks, String outputFile, int studentType) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {
            if (studentType == 1) {
                writer.println("ОТЛИЧНИКИ:\n");
            } else if (studentType == 2) {
                writer.println("ДВОЕЧНИКИ:\n");
            } else if (studentType == 0)
                writer.println("ВСЕ СТУДЕНТЫ:\n");

            List<Book> sortedBooks = new ArrayList<>(allBooks);
            sortedBooks.sort(new AverageMarkComparator());
            for (Book book : sortedBooks) {
                if (studentType == 0 || book.isGood() == studentType) {
                    writer.println("Студент: " + book.name1 + ", " + book.curse + " курс, группа " + book.group);
                    //writer.println(book);
                    writer.println("Оценки:");
                    for (WriteMark mark : book.markList) {
                        if(mark.getMark() == -1){
                            writer.println("  - Сессия " + mark.getNumSession() + ", " +
                                    mark.getSubject() + ", " + mark.getType());
                        }
                        else{
                            writer.println("  - Сессия " + mark.getNumSession() + ", " +
                                    mark.getSubject() + ", " + mark.getMark());
                        }


                    }
                    double average =  book.calculateAverageMark();
                    if(average != -1)
                        writer.println("Средний балл: "+ average);
                    else
                        writer.println("Cредний балл не может быть подсчитан");

                    book.calculateAndWriteSessionAverages(writer);
                    writer.println("\n");

                }
            }
        }
    }
    public String getName1() { return name1; }
    public String getName2() { return name2; }
    public String getName3() { return name3; }
    public int getCurse() { return curse; }
    public int getGroup() { return group; }
    public List<WriteMark> getMarkList() { return new ArrayList<>(markList); }

    public void setName1(String name1) { this.name1 = name1; }
    public void setName2(String name2) { this.name2 = name2; }
    public void setName3(String name3) { this.name3 = name3; }
    public void setCurse(int curse) { this.curse = curse; }
    public void setGroup(int group) { this.group = group; }
    public void setMarkList(List<WriteMark> markList) { this.markList = markList; }
}
