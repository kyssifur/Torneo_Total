package view.tenisdemesa;

import view.comun.Estilo;
import controller.ArchivoTorneoController;
import persistencia.PersistenciaException;
import persistencia.tenisdemesa.CriterioBusqueda;
import persistencia.tenisdemesa.ResumenTorneo;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

/** Lista los torneos guardados para buscarlos, abrirlos o eliminarlos. */
public class DialogoTorneos extends JDialog {
    private final ArchivoTorneoController archivo;
    private final IntPredicate alAbrir;
    private final Runnable alEliminar;

    private final JComboBox<CriterioBusqueda> cbCriterio = new JComboBox<>(CriterioBusqueda.values());
    private final JTextField txtBusqueda = new JTextField(22);
    private final DefaultTableModel modelo = Estilo.modelo("ID", "Nombre", "Deporte", "Fecha", "Fase");
    private final JTable tabla = Estilo.tabla(modelo, null, 1);
    private final JLabel lblAviso = new JLabel(" ");
    private final JButton btnAbrir = Estilo.boton("Abrir", Estilo.AZUL_UNSA);
    private final JButton btnEliminar = Estilo.boton("Eliminar", Estilo.ROJO);
    private final List<ResumenTorneo> resultados = new ArrayList<>();

    /**
     * @param alAbrir    intenta abrir el torneo con ese ID; devuelve true si lo logró
     * @param alEliminar se ejecuta después de eliminar un torneo
     */
    public DialogoTorneos(Window padre, ArchivoTorneoController archivo, IntPredicate alAbrir, Runnable alEliminar) {
        super(padre, "Torneos guardados", ModalityType.APPLICATION_MODAL);
        this.archivo = archivo;
        this.alAbrir = alAbrir;
        this.alEliminar = alEliminar;

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Color.WHITE);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(Estilo.subtitulo("Buscar por"));
        filtros.add(cbCriterio);
        filtros.add(txtBusqueda);
        raiz.add(filtros, BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.anchoColumnas(tabla, 45, 260, 110, 90, 150);
        raiz.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton btnCerrar = Estilo.boton("Cerrar", Estilo.GRIS);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnEliminar);
        botones.add(btnCerrar);
        botones.add(btnAbrir);
        lblAviso.setFont(Estilo.NORMAL);
        lblAviso.setForeground(Estilo.GRIS);
        JPanel sur = new JPanel(new BorderLayout(0, 8));
        sur.setOpaque(false);
        sur.add(lblAviso, BorderLayout.NORTH);
        sur.add(botones, BorderLayout.SOUTH);
        raiz.add(sur, BorderLayout.SOUTH);

        cbCriterio.addActionListener(e -> buscar());
        txtBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { buscar(); }
            @Override public void removeUpdate(DocumentEvent e) { buscar(); }
            @Override public void changedUpdate(DocumentEvent e) { buscar(); }
        });
        tabla.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) abrir();
            }
        });
        btnAbrir.addActionListener(e -> abrir());
        btnEliminar.addActionListener(e -> eliminar());
        btnCerrar.addActionListener(e -> dispose());

        setContentPane(raiz);
        getRootPane().setDefaultButton(btnAbrir);
        getRootPane().registerKeyboardAction(e -> dispose(),
            KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(760, 440);
        setLocationRelativeTo(padre);
        buscar();
    }

    private void buscar() {
        resultados.clear();
        modelo.setRowCount(0);
        try {
            resultados.addAll(archivo.buscar((CriterioBusqueda) cbCriterio.getSelectedItem(), txtBusqueda.getText()));
        } catch (PersistenciaException ex) {
            mostrarError("No se pudo consultar", ex);
        }
        for (ResumenTorneo t : resultados) {
            modelo.addRow(new Object[]{t.getId(), t.getNombre(), t.getDeporte(), t.getFechaTexto(), t.getFase()});
        }
        if (!resultados.isEmpty()) tabla.setRowSelectionInterval(0, 0);

        List<String> danados = archivo.getAdvertencias();
        lblAviso.setText(resultados.size() + " torneo(s) encontrado(s)."
            + (danados.isEmpty() ? "" : "  " + danados.size() + " dañado(s) omitido(s)."));
        lblAviso.setToolTipText(danados.isEmpty() ? null : String.join(" | ", danados));
        actualizarBotones();
    }

    private ResumenTorneo seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 || fila >= resultados.size() ? null : resultados.get(fila);
    }

    private void actualizarBotones() {
        boolean hay = seleccionado() != null;
        btnAbrir.setEnabled(hay);
        btnEliminar.setEnabled(hay);
    }

    private void abrir() {
        ResumenTorneo t = seleccionado();
        if (t != null && alAbrir.test(t.getId())) dispose();
    }

    private void eliminar() {
        ResumenTorneo t = seleccionado();
        if (t == null) return;
        int op = JOptionPane.showConfirmDialog(this,
            "¿Eliminar definitivamente el torneo #" + t.getId() + " \"" + t.getNombre() + "\"?",
            "Eliminar torneo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (op != JOptionPane.YES_OPTION) return;
        try {
            archivo.eliminar(t.getId());
            alEliminar.run();
        } catch (PersistenciaException ex) {
            mostrarError("No se pudo eliminar", ex);
        }
        buscar();
    }

    private void mostrarError(String titulo, PersistenciaException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), titulo, JOptionPane.ERROR_MESSAGE);
    }
}
