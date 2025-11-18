package studentapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class StudentController implements Initializable {

    @FXML
    private TableView<Book> leftTableView;
    @FXML
    private TableView<Book> rightTableView;

    @FXML private ChoiceBox<String> sortChoiceBox;

    @FXML
    private TableColumn<Book, String> lastNameCol;
    @FXML
    private TableColumn<Book, String> firstNameCol;
    @FXML
    private TableColumn<Book, String> middleNameCol;
    @FXML
    private TableColumn<Book, Integer> courseCol;
    @FXML
    private TableColumn<Book, Integer> groupCol;
    @FXML
    private TableColumn<Book, String> avgCol;
    @FXML
    private TableColumn<Book, String> statusCol;

    @FXML
    private TableColumn<Book, String> rightLastNameCol;
    @FXML
    private TableColumn<Book, String> rightFirstNameCol;
    @FXML
    private TableColumn<Book, String> rightMiddleNameCol;
    @FXML
    private TableColumn<Book, Integer> rightCourseCol;
    @FXML
    private TableColumn<Book, Integer> rightGroupCol;
    @FXML
    private TableColumn<Book, String> rightAvgCol;
    @FXML
    private TableColumn<Book, String> rightStatusCol;

    @FXML
    private Label leftTitleLabel;
    @FXML
    private Label rightTitleLabel;

    @FXML
    private TextField groupField;

    @FXML
    private Button excellentButton;
    @FXML
    private Button poorButton;
    @FXML
    private Button groupButton;
    @FXML
    private Button resetButton;

    private List<Book> allStudents;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupSortChoiceBox();
        loadStudents();
        displayAllStudents();
    }

    private void setupTableColumns() {
        // Настройка колонок для левой таблицы
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("name1"));
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("name2"));
        middleNameCol.setCellValueFactory(new PropertyValueFactory<>("name3"));
        courseCol.setCellValueFactory(new PropertyValueFactory<>("curse"));
        groupCol.setCellValueFactory(new PropertyValueFactory<>("group"));

        avgCol.setCellValueFactory(cellData -> {
            double avg = cellData.getValue().calculateAverageMark();
            if (avg == -1) {
                return new javafx.beans.property.SimpleStringProperty("нет");
            } else {
                return new javafx.beans.property.SimpleStringProperty(String.format("%.2f", avg));
            }
        });

        statusCol.setCellValueFactory(cellData -> {
            int status = cellData.getValue().isGood();
            switch (status) {
                case 1: return new javafx.beans.property.SimpleStringProperty("ОТЛИЧНИК");
                case 2: return new javafx.beans.property.SimpleStringProperty("ДВОЕЧНИК");
                default: return new javafx.beans.property.SimpleStringProperty("Обычный");
            }
        });

        // Настройка колонок для правой таблицы
        rightLastNameCol.setCellValueFactory(new PropertyValueFactory<>("name1"));
        rightFirstNameCol.setCellValueFactory(new PropertyValueFactory<>("name2"));
        rightMiddleNameCol.setCellValueFactory(new PropertyValueFactory<>("name3"));
        rightCourseCol.setCellValueFactory(new PropertyValueFactory<>("curse"));
        rightGroupCol.setCellValueFactory(new PropertyValueFactory<>("group"));

        rightAvgCol.setCellValueFactory(cellData -> {
            double avg = cellData.getValue().calculateAverageMark();
            if (avg == -1) {
                return new javafx.beans.property.SimpleStringProperty("нет");
            } else {
                return new javafx.beans.property.SimpleStringProperty(String.format("%.2f", avg));
            }
        });

        rightStatusCol.setCellValueFactory(cellData -> {
            int status = cellData.getValue().isGood();
            switch (status) {
                case 1: return new javafx.beans.property.SimpleStringProperty("ОТЛИЧНИК");
                case 2: return new javafx.beans.property.SimpleStringProperty("ДВОЕЧНИК");
                default: return new javafx.beans.property.SimpleStringProperty("Обычный");
            }
        });
    }

    private void loadStudents() {
        try {
            allStudents = Book.readFromFile("input.txt");
            System.out.println("Загружено студентов: " + allStudents.size());
        } catch (IOException e) {
            showAlert("Ошибка", "Не удалось загрузить данные из файла: " + e.getMessage());
        }
    }

    @FXML
    private void displayAllStudents() {
        ObservableList<Book> leftStudents = FXCollections.observableArrayList(allStudents);
        leftTableView.setItems(leftStudents);
    }

    @FXML
    private void showExcellentStudents() {
        List<Book> excellentStudents = allStudents.stream()
                .filter(student -> student.isGood() == 1)
                .collect(Collectors.toList());

        displayFilteredStudents(excellentStudents, "Отличники");
    }

    @FXML
    private void showPoorStudents() {
        List<Book> poorStudents = allStudents.stream()
                .filter(student -> student.isGood() == 2)
                .collect(Collectors.toList());

        displayFilteredStudents(poorStudents, "Двоечники");
    }

    @FXML
    private void filterByGroup() {
        String groupText = groupField.getText();
        if (groupText == null || groupText.trim().isEmpty()) {
            showAlert("Ошибка", "Введите номер группы");
            return;
        }

        try {
            int group = Integer.parseInt(groupText.trim());
            List<Book> groupStudents = allStudents.stream()
                    .filter(student -> student.getGroup() == group)
                    .collect(Collectors.toList());

            if (groupStudents.isEmpty()) {
                showAlert("Информация", "Студенты группы " + group + " не найдены");
            } else {
                displayFilteredStudents(groupStudents, "Группа " + group);
            }
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Некорректный номер группы");
        }
    }

    @FXML
    private void resetFilters() {
        rightTableView.getItems().clear();
        rightTitleLabel.setText("Результаты фильтрации");
        groupField.clear();
    }

    private void displayFilteredStudents(List<Book> students, String title) {
        ObservableList<Book> filteredData = FXCollections.observableArrayList(students);
        rightTableView.setItems(filteredData);
        rightTitleLabel.setText(title + " (" + students.size() + " чел.)");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setupSortChoiceBox() {
        ObservableList<String> sortOptions = FXCollections.observableArrayList(
                "Фамилия (А-Я)",
                "Курс (по возрастанию)",
                "Группа (по возрастанию)",
                "Средний балл (по возрастанию)",
                "Статус"
        );

        sortChoiceBox.setItems(sortOptions);
        sortChoiceBox.setValue("Фамилия (А-Я)"); // Значение по умолчанию

        sortChoiceBox.setOnAction(event -> sortLeftTableView());
    }

    // НОВЫЙ МЕТОД - сортировка таблицы
    private void sortLeftTableView() {
        if (allStudents == null || allStudents.isEmpty()) return;

        String selectedSort = sortChoiceBox.getValue();
        if (selectedSort == null) return;

        List<Book> sortedStudents = new ArrayList<>(allStudents);

        switch (selectedSort) {
            case "Фамилия (А-Я)":
                sortedStudents.sort(Comparator.comparing(Book::getName1));
                break;
            case "Курс (по возрастанию)":
                sortedStudents.sort(Comparator.comparingInt(Book::getCurse));
                break;
            case "Группа (по возрастанию)":
                sortedStudents.sort(Comparator.comparingInt(Book::getGroup));
                break;
            case "Средний балл (по возрастанию)":
                sortedStudents.sort(Comparator.comparingDouble(Book::calculateAverageMark));
                break;
            case "Статус":
                sortedStudents.sort(Comparator.comparingInt(Book::isGood));
                break;
        }

        ObservableList<Book> sortedData = FXCollections.observableArrayList(sortedStudents);
        leftTableView.setItems(sortedData);
    }



}