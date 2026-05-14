/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Controllers;

import Models.Course;
import Models.Enrollment;
import Models.Student;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class EnrollmentController implements Initializable {

    @FXML
    private TextField txtStudentId;
    @FXML
    private TextField txtCourseId;
    @FXML
    private DatePicker dpDate;
    @FXML
    private TableView<Enrollment> tblEnrollments;
    @FXML
    private TableColumn<Enrollment, Integer> colStudentId;
    @FXML
    private TableColumn<Enrollment, String> colCourseId;
    @FXML
    private TableColumn<Enrollment, String> colDate;

    EntityManagerFactory emf = Persistence.createEntityManagerFactory("JavaFXApplication14PU");
    EntityManager em = emf.createEntityManager();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colStudentId.setCellValueFactory(new PropertyValueFactory<>("student"));
        colCourseId.setCellValueFactory(new PropertyValueFactory<>("course"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("enrollmentDate"));

        loadData();
    }

    private void loadData() {
        List<Enrollment> list = em.createQuery("SELECT e FROM Enrollment e").getResultList();
        tblEnrollments.setItems(FXCollections.observableArrayList(list));
    }

    @FXML
    private void handleAdd(ActionEvent event) {
        try {
            
            int sId = Integer.parseInt(txtStudentId.getText());
            int cId = Integer.parseInt(txtCourseId.getText());
            
            Student s = em.find(Student.class, sId);
            Course c = em.find(Course.class, cId);

            if (s != null && c != null) {
                Enrollment en = new Enrollment();
                en.setStudent(s);
                en.setCourse(c);
                en.setEnrollmentDate(dpDate.getValue());

                em.getTransaction().begin();
                em.persist(en);
                em.getTransaction().commit();

                loadData();
                clearFields();
                showMsg("Added successfully");
            }
        } catch (Exception e) {
            showMsg("Erorr: " + e.getMessage());
        }
    }
    @FXML
private void handleUpdate(ActionEvent event) {
    Enrollment selected = tblEnrollments.getSelectionModel().getSelectedItem();
    
    if (selected != null) {
        try {
            if (txtStudentId.getText().isEmpty() || txtCourseId.getText().isEmpty()) {
                showMsg("Please fill in the fields first!");
                return;
            }

            int sId = Integer.parseInt(txtStudentId.getText());
            int cId = Integer.parseInt(txtCourseId.getText());
            LocalDate date = dpDate.getValue();

            em.getTransaction().begin();

            Student s = em.find(Student.class, sId);
            Course c = em.find(Course.class, cId);

            if (s != null && c != null) {
                selected.setStudent(s);
                selected.setCourse(c);
                selected.setEnrollmentDate(date);
                
                em.merge(selected); 
                em.getTransaction().commit();
                
                loadData();
                showMsg("Update successfully");
            } else {
                em.getTransaction().rollback();
                showMsg("The student or course is not found.!");
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            showMsg("erorr: " + e.getMessage());
        }
    } else {
        showMsg("Please select a row from the table to edit!");
    }
}

    @FXML
    private void handleDelete(ActionEvent event) {
        Enrollment selected = tblEnrollments.getSelectionModel().getSelectedItem();
        if (selected != null) {
            em.getTransaction().begin();
            em.remove(selected); 
            em.getTransaction().commit();
            loadData();
        }
    }

    private void clearFields() {
        txtStudentId.clear();
        txtCourseId.clear();
        dpDate.setValue(null);
    }

    private void showMsg(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}