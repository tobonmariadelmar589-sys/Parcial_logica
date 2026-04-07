import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class Logistica extends JFrame {

    private ArrayList<Envio> envios = new ArrayList<>();

    private JTextField txtCodigo, txtCliente, txtPeso, txtDistancia;
    private JComboBox<String> cbTipo;
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public Logistica() {
        setTitle("Operador Logístico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 10, 0, 10));

        JButton btnAgregar = new JButton("➕ Agregar");
        JButton btnRetirar = new JButton("➖ Retirar");
        btnAgregar.setPreferredSize(new Dimension(110, 35));
        btnRetirar.setPreferredSize(new Dimension(110, 35));
        btnAgregar.setBackground(new Color(34, 139, 34));
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.setFocusPainted(false);
        btnRetirar.setBackground(new Color(178, 34, 34));
        btnRetirar.setForeground(Color.WHITE);
        btnRetirar.setFocusPainted(false);

        panelBotones.add(btnAgregar);
        panelBotones.add(btnRetirar);
        add(panelBotones, BorderLayout.NORTH);

        
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Datos del Envío"),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCodigo    = new JTextField(10);
        txtCliente   = new JTextField(16);
        txtPeso      = new JTextField(10);
        txtDistancia = new JTextField(10);
        cbTipo       = new JComboBox<>(new String[]{"Terrestre", "Aéreo", "Marítimo"});

        // Fila 0
        gbc.gridx = 0; gbc.gridy = 0; panelForm.add(new JLabel("Número:"), gbc);
        gbc.gridx = 1;                 panelForm.add(txtCodigo, gbc);
        gbc.gridx = 2;                 panelForm.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 3;                 panelForm.add(cbTipo, gbc);

        // Fila 1
        gbc.gridx = 0; gbc.gridy = 1; panelForm.add(new JLabel("Cliente:"), gbc);
        gbc.gridx = 1;                 panelForm.add(txtCliente, gbc);
        gbc.gridx = 2;                 panelForm.add(new JLabel("Distancia en Km:"), gbc);
        gbc.gridx = 3;                 panelForm.add(txtDistancia, gbc);

        // Fila 2
        gbc.gridx = 0; gbc.gridy = 2; panelForm.add(new JLabel("Peso:"), gbc);
        gbc.gridx = 1;                 panelForm.add(txtPeso, gbc);

        JButton btnGuardar   = new JButton("Guardar");
        JButton btnCancelar  = new JButton("Cancelar");
        btnGuardar.setBackground(new Color(70, 130, 180));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelAcciones.add(btnGuardar);
        panelAcciones.add(btnCancelar);
        gbc.gridx = 2; gbc.gridwidth = 2;
        panelForm.add(panelAcciones, gbc);

        add(panelForm, BorderLayout.CENTER);

         
        String[] columnas = {"Tipo", "Código", "Cliente", "Peso", "Distancia", "Costo"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);
        tabla.getTableHeader().setBackground(new Color(50, 50, 50));
        tabla.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Listado de Envíos"));
        scroll.setPreferredSize(new Dimension(680, 180));
        add(scroll, BorderLayout.SOUTH);

    
        btnAgregar.addActionListener(e -> habilitarFormulario(true));
        btnCancelar.addActionListener(e -> limpiarFormulario());

        btnGuardar.addActionListener(e -> {
            if (guardarEnvio()) {
                limpiarFormulario();
            }
        });

        btnRetirar.addActionListener(e -> retirarEnvio());

        setVisible(true);
    }

    
    private void habilitarFormulario(boolean estado) {
        txtCodigo.setEnabled(estado);
        txtCliente.setEnabled(estado);
        txtPeso.setEnabled(estado);
        txtDistancia.setEnabled(estado);
        cbTipo.setEnabled(estado);
        if (estado) txtCodigo.requestFocus();
    }

    
    private boolean guardarEnvio() {
        String codigo    = txtCodigo.getText().trim();
        String cliente   = txtCliente.getText().trim();
        String pesoStr   = txtPeso.getText().trim();
        String distStr   = txtDistancia.getText().trim();
        String tipo      = (String) cbTipo.getSelectedItem();

        if (codigo.isEmpty() || cliente.isEmpty() || pesoStr.isEmpty() || distStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Por favor complete todos los campos.", "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Validar que el código no esté repetido
        for (Envio e : envios) {
            if (e.getCodigo().equalsIgnoreCase(codigo)) {
                JOptionPane.showMessageDialog(this,
                        "Ya existe un envío con ese código.", "Código duplicado",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        double peso, distancia;
        try {
            peso      = Double.parseDouble(pesoStr);
            distancia = Double.parseDouble(distStr);
            if (peso <= 0 || distancia <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Peso y Distancia deben ser números positivos.", "Error de datos",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        
        Envio envio;
        switch (tipo) {
            case "Aéreo":    envio = new Aereo(codigo, cliente, peso, distancia);    break;
            case "Marítimo": envio = new Maritimo(codigo, cliente, peso, distancia); break;
            default:         envio = new Terrestre(codigo, cliente, peso, distancia);
        }

        envios.add(envio);
        agregarFila(envio);
        JOptionPane.showMessageDialog(this,
                "Envío agregado correctamente.\nCosto: $" + String.format("%,.0f", envio.calcularTarifa()),
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }

    
    private void agregarFila(Envio envio) {
        modeloTabla.addRow(new Object[]{
                envio.getTipo(),
                envio.getCodigo(),
                envio.getCliente(),
                envio.getPeso(),
                envio.getDistancia(),
                String.format("$%,.0f", envio.calcularTarifa())
        });
    }

    
    private void retirarEnvio() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un envío de la tabla para retirarlo.", "Sin selección",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String codigo = (String) modeloTabla.getValueAt(fila, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Desea retirar el envío con código " + codigo + "?",
                "Confirmar retiro", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            envios.removeIf(e -> e.getCodigo().equals(codigo));
            modeloTabla.removeRow(fila);
        }
    }

    
    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtCliente.setText("");
        txtPeso.setText("");
        txtDistancia.setText("");
        cbTipo.setSelectedIndex(0);
        habilitarFormulario(false);
    }

    
    public static void main(String[] args) {
        // Apariencia nativa del sistema operativo
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(Logistica::new);
    }
}
