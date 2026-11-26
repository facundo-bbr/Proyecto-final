package AREA67.proyecto;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class MenuPausa {
    private boolean activo;
    private ShapeRenderer shapeRenderer;
    private GlyphLayout layout;

    private Sound sonidoSeleccion;

    private Rectangle rectContinuar;
    private Rectangle rectGuardar;
    private Rectangle rectOpciones;
    private Rectangle rectVolverMenu;
    private Rectangle rectSalir;

    public MenuPausa(Sound sonidoSeleccion) {
        this.activo = false;
        this.sonidoSeleccion = sonidoSeleccion;
        this.shapeRenderer = new ShapeRenderer();
        this.layout = new GlyphLayout();

        float anchoBoton = 320;
        float altoBoton = 45;

        rectContinuar = new Rectangle(0, 0, anchoBoton, altoBoton);
        rectGuardar = new Rectangle(0, 0, anchoBoton, altoBoton);
        rectOpciones = new Rectangle(0, 0, anchoBoton, altoBoton);
        rectVolverMenu = new Rectangle(0, 0, anchoBoton, altoBoton);
        rectSalir = new Rectangle(0, 0, anchoBoton, altoBoton);
    }

    public boolean isActivo() {
        return activo;
    }

    public void activar(OrthographicCamera camera) {
        this.activo = true;

        float anchoBoton = 320;
        float altoBoton = 45;

        float xBoton = camera.position.x - (anchoBoton / 2f);

        float yContinuar = camera.position.y + 65;
        float yGuardar   = camera.position.y + 15;
        float yOpciones  = camera.position.y - 35;
        float yVolver    = camera.position.y - 85;
        float ySalir     = camera.position.y - 135;

        rectContinuar.set(xBoton, yContinuar, anchoBoton, altoBoton);
        rectGuardar.set(xBoton, yGuardar, anchoBoton, altoBoton);
        rectOpciones.set(xBoton, yOpciones, anchoBoton, altoBoton);
        rectVolverMenu.set(xBoton, yVolver, anchoBoton, altoBoton);
        rectSalir.set(xBoton, ySalir, anchoBoton, altoBoton);
    }

    public void desactivar() {
        this.activo = false;
    }

    public int manejarInputYRender(SpriteBatch batch, OrthographicCamera camera, BitmapFont fuente, Texture fondoMapa) {
        if (!activo) return 0;

        // 0. DIBUJAR EL FONDO
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (fondoMapa != null) {
            batch.draw(fondoMapa, 0, 0);
        }
        batch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.1f, 0.75f, 0.2f, 0.9f);
        shapeRenderer.rect(rectContinuar.x, rectContinuar.y, rectContinuar.width, rectContinuar.height);
        shapeRenderer.rect(rectGuardar.x, rectGuardar.y, rectGuardar.width, rectGuardar.height);
        shapeRenderer.rect(rectOpciones.x, rectOpciones.y, rectOpciones.width, rectOpciones.height);
        shapeRenderer.rect(rectVolverMenu.x, rectVolverMenu.y, rectVolverMenu.width, rectVolverMenu.height);
        shapeRenderer.rect(rectSalir.x, rectSalir.y, rectSalir.width, rectSalir.height);
        shapeRenderer.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        fuente.setColor(Color.RED);
        fuente.getData().setScale(2.5f);
        String textoPausa = "PAUSA";
        layout.setText(fuente, textoPausa);
        float xPausa = camera.position.x - (layout.width / 2f);
        float yPausa = camera.position.y + 150;
        fuente.draw(batch, textoPausa, xPausa, yPausa);

        fuente.getData().setScale(1.1f);
        fuente.setColor(Color.RED);

        String textoCont = "Continuar";
        layout.setText(fuente, textoCont);
        float xCont = rectContinuar.x + (rectContinuar.width - layout.width) / 2f;
        float yContTexto = rectContinuar.y + (rectContinuar.height + layout.height) / 2f - 4;
        fuente.draw(batch, textoCont, xCont, yContTexto);

        String textoGuardar = "Guardar partida";
        layout.setText(fuente, textoGuardar);
        float xGuardar = rectGuardar.x + (rectGuardar.width - layout.width) / 2f;
        float yGuardarTexto = rectGuardar.y + (rectGuardar.height + layout.height) / 2f - 4;
        fuente.draw(batch, textoGuardar, xGuardar, yGuardarTexto);

        String textoOpc = "Opciones";
        layout.setText(fuente, textoOpc);
        float xOpc = rectOpciones.x + (rectOpciones.width - layout.width) / 2f;
        float yOpcTexto = rectOpciones.y + (rectOpciones.height + layout.height) / 2f - 4;
        fuente.draw(batch, textoOpc, xOpc, yOpcTexto);

        String textoVolver = "Volver al menu";
        layout.setText(fuente, textoVolver);
        float xVolver = rectVolverMenu.x + (rectVolverMenu.width - layout.width) / 2f;
        float yVolverTexto = rectVolverMenu.y + (rectVolverMenu.height + layout.height) / 2f - 4;
        fuente.draw(batch, textoVolver, xVolver, yVolverTexto);

        String textoSalir = "Salir";
        layout.setText(fuente, textoSalir);
        float xSalir = rectSalir.x + (rectSalir.width - layout.width) / 2f;
        float ySalirTexto = rectSalir.y + (rectSalir.height + layout.height) / 2f - 4;
        fuente.draw(batch, textoSalir, xSalir, ySalirTexto);

        batch.end();

        if (Gdx.input.justTouched()) {
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPos);

            if (rectContinuar.contains(touchPos.x, touchPos.y)) {
                if (sonidoSeleccion != null) sonidoSeleccion.play(1.0f);
                desactivar();
                return 1;
            }
            if (rectGuardar.contains(touchPos.x, touchPos.y)) {
                if (sonidoSeleccion != null) sonidoSeleccion.play(1.0f);
                desactivar();
                return 5;
            }
            if (rectOpciones.contains(touchPos.x, touchPos.y)) {
                if (sonidoSeleccion != null) sonidoSeleccion.play(1.0f);
                return 4;
            }
            if (rectVolverMenu.contains(touchPos.x, touchPos.y)) {
                if (sonidoSeleccion != null) sonidoSeleccion.play(1.0f);
                desactivar();
                return 2;
            }
            if (rectSalir.contains(touchPos.x, touchPos.y)) {
                if (sonidoSeleccion != null) sonidoSeleccion.play(1.0f);
                return 3;
            }
        }

        return 0;
    }

    public void recargarRecursos() {
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
        shapeRenderer = new ShapeRenderer();
    }

    public void dispose() {
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
        if (sonidoSeleccion != null) {
            sonidoSeleccion.dispose();
        }
    }
}