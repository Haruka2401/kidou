import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JButton;

// Un botón que se dibuja como una tarjeta vertical
public class Tarjeta extends JButton {

    private BufferedImage foto; // null si no hay imagen

    public Tarjeta(String nombre, String rutaImagen) {
        super(nombre);
        if (!rutaImagen.isEmpty()) {
            try {
                foto = ImageIO.read(new File(rutaImagen));
            } catch (IOException error) {
                foto = null; // si falla, se ve el degradado
            }
        }
        setPreferredSize(new Dimension(150, 220));
        setContentAreaFilled(false); // quita el aspecto de botón normal
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setRolloverEnabled(true);    // detecta el ratón encima
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D dibujo = (Graphics2D) g.create();
        dibujo.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // Fondo plano: cambia de color con el ratón encima
        boolean encima = getModel().isRollover();
        dibujo.setColor(encima ? App.SECUNDARIO : App.PRIMARIO);
        dibujo.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

        if (foto != null) {
            // Rellena la tarjeta sin deformar la foto (recorta lo que sobra)
            double escala = Math.max((double) getWidth() / foto.getWidth(),
                    (double) getHeight() / foto.getHeight());
            int ancho = (int) Math.ceil(foto.getWidth() * escala);
            int alto = (int) Math.ceil(foto.getHeight() * escala);

            dibujo.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
            dibujo.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            dibujo.drawImage(foto, (getWidth() - ancho) / 2, (getHeight() - alto) / 2,
                    ancho, alto, null);

            // Sombra abajo para que el nombre se lea
            dibujo.setPaint(new GradientPaint(0, getHeight() - 70, new Color(0, 0, 0, 0),
                    0, getHeight(), new Color(0, 0, 0, 210)));
            dibujo.fillRect(0, getHeight() - 70, getWidth(), 70);

            if (encima) { // marco de color al pasar el ratón
                dibujo.setColor(App.SECUNDARIO);
                dibujo.setStroke(new BasicStroke(8));
                dibujo.drawRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        }

        // Nombre abajo a la derecha
        // Sobre turquesa (sin foto) la letra va en negro
        dibujo.setColor(encima && foto == null ? App.FONDO : App.TEXTO);
        dibujo.setFont(new Font("Avenir Next", Font.BOLD, 16));
        FontMetrics medidas = dibujo.getFontMetrics();
        int x = Math.max(10, getWidth() - medidas.stringWidth(getText()) - 12);
        dibujo.drawString(getText(), x, getHeight() - 14);

        dibujo.dispose();
    }
}
