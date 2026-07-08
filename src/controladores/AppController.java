package controladores;

import java.io.*;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import modelo.*;

public class AppController implements Initializable {

    @FXML private RadioButton rbMedicamento;
    @FXML private RadioButton rbSuplemento;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDosis;
    @FXML private DatePicker dpVencimiento;
    @FXML private VBox panelMedicamento;
    @FXML private RadioButton rbRecetaSi;
    @FXML private VBox panelSuplemento;
    @FXML private ComboBox<String> cmbObjetivo;
    @FXML private ListView<Producto> lvProductos;
    @FXML private Label lblEstado;
    @FXML private RadioButton rbRecetaNo;
    
    
    private ArrayList<Producto> listaProductos;
    private final String ARCHIVO_DAT = "inventario.dat";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        listaProductos = new ArrayList<>();
        
        cmbObjetivo.getItems().addAll("Vitaminas", "Deportivo", "Proteínas", "Ácidos grasos");
        
        cargarDatosArchivo();
        actualizarListaVisual();
    }

    @FXML
    private void cambiarTipoProducto() {
        if (rbMedicamento.isSelected()) {
            panelMedicamento.setDisable(false);
            panelSuplemento.setDisable(true);
            cmbObjetivo.setValue(null);
        } else {
            panelMedicamento.setDisable(true);
            panelSuplemento.setDisable(false);
        }
    }

    @FXML
    private void agregarProducto() {
        try {
            validarCampos();
            
            Producto nuevo;
            String nombre = txtNombre.getText().trim();
            String dosis = txtDosis.getText().trim();
            LocalDate fecha = dpVencimiento.getValue();

            if (rbMedicamento.isSelected()) {
                boolean requiereReceta = rbRecetaSi.isSelected();
                nuevo = new Medicamento(nombre, dosis, fecha, requiereReceta);
            } else {
                String objetivo = cmbObjetivo.getValue();
                nuevo = new Suplemento(nombre, dosis, fecha, objetivo);
            }

            listaProductos.add(nuevo);
            guardarDatosArchivo();
            actualizarListaVisual();
            limpiarFormulario();
            lblEstado.setText("Producto agregado con éxito.");
            
        } catch (DatosInvalidosException e) {
            mostrarAlertaError(e.getMessage());
        }
    }

    @FXML
    private void modificarProducto() {
        Producto seleccionado = lvProductos.getSelectionModel().getSelectedItem();
        
        if (seleccionado == null) {
            mostrarAlertaError("Debe seleccionar un producto de la lista para modificarlo.");
            return;
        }

        try {
            validarCampos();
            
            seleccionado.setNombre(txtNombre.getText().trim());
            seleccionado.setDosis(txtDosis.getText().trim());
            seleccionado.setFechaVencimiento(dpVencimiento.getValue());

            int indice = listaProductos.indexOf(seleccionado);
            if (rbMedicamento.isSelected()) {
                boolean requiereReceta = rbRecetaSi.isSelected();
                listaProductos.set(indice, new Medicamento(seleccionado.getNombre(), seleccionado.getDosis(), seleccionado.getFechaVencimiento(), requiereReceta));
            } else {
                String objetivo = cmbObjetivo.getValue();
                listaProductos.set(indice, new Suplemento(seleccionado.getNombre(), seleccionado.getDosis(), seleccionado.getFechaVencimiento(), objetivo));
            }

            guardarDatosArchivo();
            actualizarListaVisual();
            limpiarFormulario();
            lblEstado.setText("Producto modificado correctamente.");
            
        } catch (DatosInvalidosException e) {
            mostrarAlertaError(e.getMessage());
        }
    }

    @FXML
    private void eliminarProducto() {
        Producto seleccionado = lvProductos.getSelectionModel().getSelectedItem();
        
        if (seleccionado == null) {
            mostrarAlertaError("Por favor, seleccione el producto que desea eliminar.");
            return;
        }

        listaProductos.remove(seleccionado);
        guardarDatosArchivo();
        actualizarListaVisual();
        limpiarFormulario();
        lblEstado.setText("Producto eliminado correctamente.");
    }

    @FXML
    private void seleccionarProducto() {
        Producto seleccionado = lvProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            txtNombre.setText(seleccionado.getNombre());
            txtDosis.setText(seleccionado.getDosis());
            dpVencimiento.setValue(seleccionado.getFechaVencimiento());

            if (seleccionado instanceof Medicamento) {
                rbMedicamento.setSelected(true);
                cambiarTipoProducto();
                Medicamento med = (Medicamento) seleccionado;
                if (med.isRequiereReceta()) {
                    rbRecetaSi.setSelected(true);
                } else {
                    rbRecetaNo.setSelected(true);
                }
            } else if (seleccionado instanceof Suplemento) {
                rbSuplemento.setSelected(true);
                cambiarTipoProducto();
                Suplemento sup = (Suplemento) seleccionado;
                cmbObjetivo.setValue(sup.getObjetivo());
            }
        }
    }

    @FXML
    private void limpiarFormulario() {
        txtNombre.clear();
        txtDosis.clear();
        dpVencimiento.setValue(null);
        rbMedicamento.setSelected(true);
        cambiarTipoProducto();
        rbRecetaNo.setSelected(true);
        lvProductos.getSelectionModel().clearSelection();
    }


    private void validarCampos() throws DatosInvalidosException {
        if (txtNombre.getText() == null || txtNombre.getText().trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre comercial no puede estar vacío.");
        }
        if (txtDosis.getText() == null || txtDosis.getText().trim().isEmpty()) {
            throw new DatosInvalidosException("La dosis o presentación no puede estar vacía.");
        }
        if (dpVencimiento.getValue() == null) {
            throw new DatosInvalidosException("Debe seleccionar una fecha de vencimiento.");
        }
        if (dpVencimiento.getValue().isBefore(LocalDate.now())) {
            throw new DatosInvalidosException("Alerta: El producto ingresado ya se encuentra vencido.");
        }
        if (rbSuplemento.isSelected() && cmbObjetivo.getValue() == null) {
            throw new DatosInvalidosException("Debe seleccionar un objetivo para el suplemento.");
        }
    }

    private void actualizarListaVisual() {
        
        lvProductos.getItems().clear();
        for (Producto p : listaProductos) {
            lvProductos.getItems().add(p);
        }
    }

    private void mostrarAlertaError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error de Validación");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }


    private void guardarDatosArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_DAT))) {
            oos.writeObject(listaProductos);
        } catch (IOException e) {
            lblEstado.setText("Error crítico al guardar los datos.");
            System.err.println("Error de escritura: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void cargarDatosArchivo() {
        File f = new File(ARCHIVO_DAT);
        if (f.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
                listaProductos = (ArrayList<Producto>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                lblEstado.setText("Error al cargar el archivo de datos.");
                System.err.println("Error de lectura: " + e.getMessage());
            }
        }
    }
}