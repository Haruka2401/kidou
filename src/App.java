import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Desktop;
import java.awt.GridLayout;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class App {

    // ---------- DATOS ----------
    // Un pack: nombre, aplicación, ruta de la imagen y lista de webs
    record Pack(String nombre, String app, String imagen, List<String> webs) {}

    static final Path ARCHIVO = Path.of(System.getProperty("user.home"), ".kidou-packs.txt");
    static final List<Pack> packs = new ArrayList<>();
    static JFrame ventana;
    static JPanel lista;

    // ---------- INICIO ----------
    public static void main(String[] args) {
        // Barra de título oscura en Mac (debe ir lo primero)
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameDarkAqua");

        SwingUtilities.invokeLater(() -> {
            aplicarTema();
            ventana = new JFrame("Kidou");
            ventana.setSize(540, 600);
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setLocationRelativeTo(null);

            lista = new JPanel();
            lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));

            JButton nuevo = new JButton("+ Nuevo pack");
            nuevo.addActionListener(e -> formulario(-1)); // -1 = pack nuevo
            nuevo.setFont(nuevo.getFont().deriveFont(Font.BOLD, 15f));
            estiloPlano(nuevo);

            JPanel abajo = new JPanel(new BorderLayout());
            abajo.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
            abajo.add(nuevo);

            JScrollPane scroll = new JScrollPane(lista);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(16); // scroll más rápido

            ventana.add(cabecera(), BorderLayout.NORTH);
            ventana.add(scroll, BorderLayout.CENTER);
            ventana.add(abajo, BorderLayout.SOUTH);

            cargar();
            pintar();
            ventana.setVisible(true);
        });
    }

    // ---------- ESTILO ----------
    // Colores de la app: cámbialos aquí
    static final Color FONDO = new Color(0x0A0A0A);
    static final Color PRIMARIO = new Color(0x6E5ADC);
    static final Color SECUNDARIO = new Color(0x2DD4BF);
    static final Color TEXTO = new Color(0xF4F4F8);
    static final Color AZUL = new Color(0x3B82F6);

    static final String FUENTE = "DIN Alternate"; // cambia la fuente aquí

    static void aplicarTema() {
        FlatDarkLaf.setup();
        UIManager.put("defaultFont", new Font(FUENTE, Font.PLAIN, 14));
        UIManager.put("Panel.background", FONDO);
        UIManager.put("OptionPane.background", FONDO);
        UIManager.put("Label.foreground", TEXTO);

        // Botones planos (los "default" son los destacados de los diálogos)
        for (String tipo : new String[] {"Button.", "Button.default."}) {
            UIManager.put(tipo + "background", PRIMARIO);
            UIManager.put(tipo + "focusedBackground", PRIMARIO);
            UIManager.put(tipo + "foreground", TEXTO);
            UIManager.put(tipo + "hoverBackground", SECUNDARIO);
            UIManager.put(tipo + "hoverForeground", FONDO);
            UIManager.put(tipo + "pressedBackground", SECUNDARIO);
            UIManager.put(tipo + "pressedForeground", FONDO);
            UIManager.put(tipo + "borderWidth", 0);
        }
        UIManager.put("Button.arc", 12);
        UIManager.put("Button.shadowWidth", 0);   // sin relieve
        UIManager.put("Component.focusWidth", 0);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);

        // Menú del clic derecho
        UIManager.put("MenuItem.selectionBackground", SECUNDARIO);
        UIManager.put("MenuItem.selectionForeground", FONDO);
    }

    // Botón transparente con borde azul; se rellena al pasar el ratón
    static void estiloPlano(JButton boton) {
        boton.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(java.awt.Graphics g, JComponent c) {
                java.awt.Graphics2D dibujo = (java.awt.Graphics2D) g.create();
                dibujo.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                dibujo.setColor(AZUL);
                dibujo.setStroke(new java.awt.BasicStroke(2)); // grosor del borde

                if (boton.getModel().isRollover()) {
                    dibujo.fillRoundRect(1, 1, c.getWidth() - 2, c.getHeight() - 2, 20, 20);
                }
                dibujo.drawRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, 20, 20);
                dibujo.dispose();

                super.paint(g, c); // escribe el texto encima
            }
        });
        boton.setOpaque(false);           // sin fondo: transparente
        boton.setRolloverEnabled(true);   // detecta el ratón encima
        boton.setFocusPainted(false);
        boton.setForeground(TEXTO);
        boton.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20)); // solo margen

        // Letra negra cuando está relleno
        boton.getModel().addChangeListener(e ->
                boton.setForeground(boton.getModel().isRollover() ? FONDO : TEXTO));
    }

    // Mismo borde que el botón: azul y redondeado
    static void estiloCampo(JComponent campo) {
        campo.setOpaque(false); // sin fondo, para que no asomen las esquinas
        campo.setBorder(new javax.swing.border.EmptyBorder(8, 12, 8, 12) {
            @Override
            public void paintBorder(java.awt.Component c, java.awt.Graphics g,
                    int x, int y, int ancho, int alto) {
                java.awt.Graphics2D dibujo = (java.awt.Graphics2D) g.create();
                dibujo.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                dibujo.setColor(AZUL);
                dibujo.setStroke(new java.awt.BasicStroke(2));
                dibujo.drawRoundRect(x + 1, y + 1, ancho - 3, alto - 3, 20, 20);
                dibujo.dispose();
            }
        });
    }

    // Menú del clic derecho: fondo negro, borde azul y relleno al pasar
    static void estiloMenu(JPopupMenu menu) {
        menu.setBackground(FONDO);
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AZUL, 2, true),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));

        for (java.awt.Component elemento : menu.getComponents()) {
            JMenuItem opcion = (JMenuItem) elemento;
            opcion.setUI(new javax.swing.plaf.basic.BasicMenuItemUI() {
                @Override
                protected void installDefaults() {
                    super.installDefaults();
                    selectionBackground = AZUL; // color con el ratón encima
                    selectionForeground = FONDO;
                }
            });
            opcion.setOpaque(true);
            opcion.setBackground(FONDO);
            opcion.setForeground(TEXTO);
            opcion.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 40));
        }
    }

    // Color de lo que se escribe y del cursor
    static void colorTexto(javax.swing.text.JTextComponent campo) {
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO); // la rayita que parpadea
    }

    // Título visible sobre fondo negro
    static JLabel etiqueta(String texto) {
        JLabel titulo = new JLabel(texto);
        titulo.setForeground(TEXTO);
        return titulo;
    }

    // Ventana emergente con nuestros botones.
    // Devuelve true si se pulsa el primero. textoNo puede ser null.
    static boolean dialogo(Object contenido, String titulo, String textoSi, String textoNo) {
        JButton si = new JButton(textoSi);
        estiloPlano(si);
        List<JButton> botones = new ArrayList<>(List.of(si));

        if (textoNo != null) {
            JButton no = new JButton(textoNo);
            estiloPlano(no);
            botones.add(no);
        }

        JOptionPane panel = new JOptionPane(contenido, JOptionPane.PLAIN_MESSAGE,
                JOptionPane.DEFAULT_OPTION, null, botones.toArray(), si);
        if (contenido instanceof String mensaje) panel.setMessage(etiqueta(mensaje));
        for (JButton boton : botones) {
            boton.addActionListener(e -> panel.setValue(boton)); // cierra la ventana
        }

        JDialog emergente = panel.createDialog(ventana, titulo);
        emergente.setVisible(true); // espera aquí hasta que se cierre
        emergente.dispose();
        return panel.getValue() == si;
    }

    // Título de arriba
    static JPanel cabecera() {
        JLabel titulo = new JLabel("KIDOU");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 30f));

        JLabel subtitulo = new JLabel(" Selecciona tu pack ");
        subtitulo.setForeground(SECUNDARIO);

        // Centrados en horizontal
        titulo.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        subtitulo.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 18, 0, 18));
        panel.add(titulo);
        panel.add(subtitulo);
        return panel;
    }

    // ---------- PANTALLA ----------
    // Vuelve a dibujar una tarjeta por cada pack
    static void pintar() {
        lista.removeAll();
        lista.setLayout(new BorderLayout());

        JPanel rejilla = new JPanel(new GridLayout(0, 3, 15, 15)); // 3 columnas
        rejilla.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        for (int i = 0; i < packs.size(); i++) {
            int posicion = i;
            Pack pack = packs.get(i);

            Tarjeta tarjeta = new Tarjeta(pack.nombre(), pack.imagen());
            tarjeta.addActionListener(e -> abrirPack(pack));

            // Menú con clic derecho
            JPopupMenu menu = new JPopupMenu();
            JMenuItem editar = new JMenuItem("Editar");
            editar.addActionListener(e -> formulario(posicion));
            JMenuItem borrar = new JMenuItem("Borrar");
            borrar.addActionListener(e -> borrar(posicion));
            menu.add(editar);
            menu.add(borrar);
            estiloMenu(menu);
            tarjeta.setComponentPopupMenu(menu);

            rejilla.add(tarjeta);
        }

        lista.add(rejilla, BorderLayout.NORTH);
        lista.revalidate();
        lista.repaint();
    }

    // Ventana para crear o editar un pack
    static void formulario(int posicion) {
        JTextField nombre = new JTextField(20);
        JTextField app = new JTextField(20);
        JTextArea webs = new JTextArea(6, 20);

        String[] imagen = {""}; // array para poder cambiarlo dentro del botón
        JLabel textoImagen = etiqueta("Sin imagen");
        JButton elegir = new JButton("Elegir imagen...");
        estiloPlano(elegir);
        elegir.addActionListener(e -> {
            // Ventana de archivos del propio Mac (la del Finder)
            java.awt.Dialog padre = (java.awt.Dialog) SwingUtilities.getWindowAncestor(elegir);
            java.awt.FileDialog selector = new java.awt.FileDialog(
                    padre, "Elegir imagen", java.awt.FileDialog.LOAD);
            selector.setFilenameFilter((carpeta, archivo) ->
                    archivo.toLowerCase().matches(".*\\.(jpg|jpeg|png|gif)"));
            selector.setVisible(true); // espera a que elijas

            if (selector.getFile() != null) { // null = cancelado
                imagen[0] = Path.of(selector.getDirectory(), selector.getFile()).toString();
                textoImagen.setText(selector.getFile());
            }
        });

        if (posicion >= 0) { // si editamos, rellenamos los campos
            Pack actual = packs.get(posicion);
            nombre.setText(actual.nombre());
            app.setText(actual.app());
            webs.setText(String.join("\n", actual.webs()));
            imagen[0] = actual.imagen();
            if (!imagen[0].isEmpty()) {
                textoImagen.setText(Path.of(imagen[0]).getFileName().toString());
            }
        }

        JScrollPane cajaWebs = new JScrollPane(webs);
        estiloCampo(nombre);
        estiloCampo(app);
        estiloCampo(cajaWebs);
        colorTexto(nombre);
        colorTexto(app);
        colorTexto(webs);
        webs.setOpaque(false); // la lista de webs va dentro de una caja con scroll
        cajaWebs.getViewport().setOpaque(false);

        Object[] campos = {
            etiqueta("Nombre del pack:"), nombre,
            etiqueta("Aplicación (opcional):"), app,
            etiqueta("Webs y playlist (una por línea):"), cajaWebs,
            elegir, textoImagen
        };

        if (!dialogo(campos, "Pack", "Guardar", "Cancelar")) return;

        if (nombre.getText().isBlank()) {
            avisar("El pack necesita un nombre.");
            return;
        }

        List<String> listaWebs = new ArrayList<>();
        for (String web : webs.getText().split("\\s+")) {
            if (!web.isEmpty()) listaWebs.add(web);
        }

        Pack pack = new Pack(limpiar(nombre.getText()), limpiar(app.getText()),
                limpiar(imagen[0]), listaWebs);

        if (posicion >= 0) packs.set(posicion, pack);
        else packs.add(pack);

        guardar();
        pintar();
    }

    static void borrar(int posicion) {
        if (!dialogo("¿Borrar este pack?", "Borrar", "Borrar", "Cancelar")) return;

        packs.remove(posicion);
        guardar();
        pintar();
    }

    // Quita tabuladores, porque los usamos para separar datos
    static String limpiar(String texto) {
        return texto.replace("\t", " ").trim();
    }

    static void avisar(String mensaje) {
        dialogo(mensaje, "Aviso", "Vale", null);
    }

    // ---------- ABRIR ----------
    static void abrirPack(Pack pack) {
        if (!pack.app().isEmpty()) abrirApp(pack.app());
        for (String web : pack.webs()) abrirWeb(web);
    }

    static void abrirWeb(String direccion) {
        try {
            if (!direccion.contains("://")) direccion = "https://" + direccion;
            Desktop.getDesktop().browse(new URI(direccion));
        } catch (Exception error) {
            avisar("No se pudo abrir la web: " + direccion);
        }
    }

    static void abrirApp(String nombre) {
        try {
            Process proceso = new ProcessBuilder("open", "-a", nombre).start();
            if (proceso.waitFor() != 0) avisar("No encuentro la aplicación: " + nombre);
        } catch (Exception error) {
            avisar("No se pudo abrir: " + nombre);
        }
    }

    // ---------- ARCHIVO ----------
    // Cada línea es un pack: nombre, app, imagen y webs separados por tabuladores
    static void guardar() {
        List<String> lineas = new ArrayList<>();
        for (Pack pack : packs) {
            lineas.add(pack.nombre() + "\t" + pack.app() + "\timg:" + pack.imagen()
                    + "\t" + String.join("\t", pack.webs()));
        }
        try {
            Files.write(ARCHIVO, lineas);
        } catch (IOException error) {
            avisar("No se pudieron guardar los packs.");
        }
    }

    static void cargar() {
        if (!Files.exists(ARCHIVO)) return; // primera vez: no hay packs

        try {
            for (String linea : Files.readAllLines(ARCHIVO)) {
                String[] datos = linea.split("\t");
                if (datos[0].isBlank()) continue;

                String app = datos.length > 1 ? datos[1] : "";
                List<String> webs = new ArrayList<>();
                String imagen = "";
                for (int i = 2; i < datos.length; i++) {
                    if (datos[i].startsWith("img:")) imagen = datos[i].substring(4);
                    else if (!datos[i].isEmpty()) webs.add(datos[i]);
                }

                packs.add(new Pack(datos[0], app, imagen, webs));
            }
        } catch (IOException error) {
            avisar("No se pudieron leer los packs. Cierro para no sobrescribirlos.");
            System.exit(1);
        }
    }
}
