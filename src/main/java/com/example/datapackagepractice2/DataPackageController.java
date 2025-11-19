package com.example.datapackagepractice2;

import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DataPackageController
{
    @javafx.fxml.FXML
    private TableColumn<DataPackage, String> packageNameColumn;
    @javafx.fxml.FXML
    private TextField priceTextfield;
    @javafx.fxml.FXML
    private ComboBox<String> validityComboInput;
    @javafx.fxml.FXML
    private Label bestPackageLabel;
    @javafx.fxml.FXML
    private TableColumn<DataPackage, Double> dataAmountColumn;
    @javafx.fxml.FXML
    private TableView<DataPackage> dataPackageTableView;
    @javafx.fxml.FXML
    private ComboBox<String> validityComboFilter;
    @javafx.fxml.FXML
    private TextField priceFilterTextfield;
    @javafx.fxml.FXML
    private TextField dataAmountTextfield;
    @javafx.fxml.FXML
    private TableColumn<DataPackage, String> availabilityColumn;
    @javafx.fxml.FXML
    private TableColumn<DataPackage, LocalDate> offerEndsColumn;
    @javafx.fxml.FXML
    private TableColumn<DataPackage, String> validityColumn;
    @javafx.fxml.FXML
    private ComboBox<String> availabilityComboInput;
    @javafx.fxml.FXML
    private TextField packageNameTextfield;
    @javafx.fxml.FXML
    private Label errorLabel;
    @javafx.fxml.FXML
    private TableColumn<DataPackage, Double> priceColumn;
    @javafx.fxml.FXML
    private DatePicker offerEndsDatepicker;

    @javafx.fxml.FXML
    public void initialize() throws IOException{
        packageNameColumn.setCellValueFactory(new PropertyValueFactory<>("packageName"));
        dataAmountColumn.setCellValueFactory(new PropertyValueFactory<>("dataAmount"));
        validityColumn.setCellValueFactory(new PropertyValueFactory<>("validity"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        availabilityColumn.setCellValueFactory(new PropertyValueFactory<>("availability"));
        offerEndsColumn.setCellValueFactory(new PropertyValueFactory<>("offerEnds"));

        validityComboInput.getItems().addAll("3 days", "7 days", "15 days", "30 days", "Unlimited");
        availabilityComboInput.getItems().addAll("App only", "Recharge only", "App and recharge");
        validityComboFilter.getItems().addAll("3 days", "7 days", "15 days", "30 days", "Unlimited");

        //read file
        File file = new File("dataPackage.bin");

        if (!file.exists()) {
            return;
        }

        FileInputStream fis = new FileInputStream(file);
        ObjectInputStream ois = new ObjectInputStream(fis);

        try{
            while (true){
                DataPackage dataPackage = (DataPackage) ois.readObject();
                dataPackageArrayList.add(dataPackage);
            }
        } catch (EOFException eof){
            System.out.println("End of file reached");
        } catch (ClassNotFoundException cnf) {
            System.out.println("Class not found");
        }

        dataPackageTableView.getItems().addAll(dataPackageArrayList);
    }

    ArrayList<DataPackage> dataPackageArrayList = new ArrayList<>();

    @javafx.fxml.FXML
    public void createPackageButton(ActionEvent actionEvent) throws IOException {
        if (packageNameTextfield.getText().trim().isEmpty()){
            errorLabel.setText("Please enter package name properly");
            return;
        }

        if (dataAmountTextfield.getText().trim().isEmpty()){
            errorLabel.setText("Please enter data amount properly");
            return;
        }

        if (validityComboInput.getValue()==null){
            errorLabel.setText("Please select a validity");
            return;
        }

        if (priceTextfield.getText().trim().isEmpty()){
            errorLabel.setText("Please enter price properly");
            return;
        }

        if (availabilityComboInput.getValue()==null){
            errorLabel.setText("Please select an availability");
            return;
        }

        if (offerEndsDatepicker.getValue()==null){
            errorLabel.setText("Please select a offer end date");
            return;
        }

        for (DataPackage d: dataPackageArrayList){
            if (packageNameTextfield.getText().equals(d.getPackageName())){
                errorLabel.setText("This package name already exists");
                return;
            }
        }

        DataPackage dp = new DataPackage(
                packageNameTextfield.getText(),
                Double.parseDouble(dataAmountTextfield.getText()),
                validityComboInput.getValue(),
                Double.parseDouble(priceTextfield.getText()),
                availabilityComboInput.getValue(),
                offerEndsDatepicker.getValue());

        //write file
        File file = new File("dataPackage.bin");
        FileOutputStream fos;
        ObjectOutputStream oos;

        if (file.exists()) {
            fos = new FileOutputStream(file, true);
            oos = new AppendableObjectOutputStream(fos);
        } else {
            fos = new FileOutputStream(file, true);
            oos = new ObjectOutputStream(fos);
        }

        oos.writeObject(dp);
        oos.close();

        dataPackageArrayList.add(dp);
        errorLabel.setText("Package has been created successfully");

        dataPackageTableView.getItems().clear();
        dataPackageTableView.getItems().addAll(dataPackageArrayList);
    }

    @javafx.fxml.FXML
    public void bestPackageButton(ActionEvent actionEvent) {
        DataPackage bestPackage = dataPackageArrayList.get(0);
        double pricePerDataTemp = bestPackage.getPrice()/bestPackage.getDataAmount();
        for(DataPackage d: dataPackageArrayList){
            double pricePerData = d.getPrice()/d.getDataAmount();
            if (pricePerData<pricePerDataTemp){
                bestPackage = d;
            }
        }
        bestPackageLabel.setText("The best value package is " + bestPackage.getPackageName());
    }

    @javafx.fxml.FXML
    public void resetFilterButton(ActionEvent actionEvent) {
        dataPackageTableView.getItems().clear();
        dataPackageTableView.getItems().addAll(dataPackageArrayList);
    }

    @javafx.fxml.FXML
    public void filterButton(ActionEvent actionEvent) {
        dataPackageTableView.getItems().clear();
        for (DataPackage d: dataPackageArrayList){
            if(validityComboFilter.getValue().equals(d.getValidity()) && d.getPrice() <= Double.parseDouble(priceFilterTextfield.getText())){
                dataPackageTableView.getItems().addAll(d);
            }
        }
    }
}