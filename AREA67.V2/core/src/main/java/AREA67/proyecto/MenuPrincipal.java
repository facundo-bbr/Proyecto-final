package AREA67.proyecto;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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
import com.badlogic.gdx.utils.ScreenUtils;

public class MenuPrincipal {
    private boolean enMenuPrincipal;
    private GlyphLayout layout;
    private ShapeRenderer shapeRenderer;

    private Sound sonidoSeleccion;

    private Rectangle rectPlay;
    private Rectangle rectCargar;
    private Rectangle rectConfig;
    private Rectangle rectSalir;

    public MenuPrincipal(Sound sonidoSeleccion) {
        this.enMenuPrincipal = false;
        this.sonidoSeleccion = sonidoSeleccion;
        this.layout = new GlyphLayout();
        this.shapeRenderer = new ShapeRenderer();

        this.rectPlay = new Rectangle(250, 340, 300, 45);
        this.rectCargar = new Rectangle(250, 280, 300, 45);
        this.rectConfig = new Rectangle(250, 220, 300, 45);
        this.rectSalir = new Rectangle(250, 160, 300, 45);
    }

    public void setEnMenuPrincipal(boolean enMenuPrincipal) {
        this.enMenuPrincipal = enMenuPrincipal;
    }

    public int manejarMenu(SpriteBatch batch, OrthographicCamera camera, BitmapFont fuenteMenu, Texture fondoMap) {
        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1f);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        if (fondoMap != null) {
            batch.draw(fondoMap, 0, 0);
        }

        if (!enMenuPrincipal) {
            fuenteMenu.setColor(Color.RED);
            fuenteMenu.getData().setScale(2.5f);
            String textoTitulo = "Area 67";
            layout.setText(fuenteMenu, textoTitulo);
            float xTitulo = (camera.viewportWidth - layout.width) / 2f;
            fuenteMenu.draw(batch, textoTitulo, xTitulo, 420);

            fuenteMenu.setColor(Color.WHITE);
            fuenteMenu.getData().setScale(1.1f);
            String textoPress = "PRESS ANY KEY OR CLICK TO START";
            layout.setText(fuenteMenu, textoPress);
            float xPress = (camera.viewportWidth - layout.width) / 2f;
            fuenteMenu.draw(batch, textoPress, xPress, 300);

            if (Gdx.input.isTouched() || Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {
                enMenuPrincipal = true;
            }
        } else {
            boolean hayPartida = GestorGuardado.existePartidaGuardada();
            batch.end();

            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

            shapeRenderer.setColor(0.1f, 0.75f, 0.2f, 0.9f);
            shapeRenderer.rect(rectPlay.x, rectPlay.y, rectPlay.width, rectPlay.height);

            if (hayPartida) {
                shapeRenderer.setColor(0.1f, 0.55f, 0.85f, 0.9f);
            } else {
                shapeRenderer.setColor(0.35f, 0.35f, 0.35f, 0.6f);
            }
            shapeRenderer.rect(rectCargar.x, rectCargar.y, rectCargar.width, rectCargar.height);

            shapeRenderer.setColor(0.1f, 0.75f, 0.2f, 0.9f);
            shapeRenderer.rect(rectConfig.x, rectConfig.y, rectConfig.width, rectConfig.height);
            shapeRenderer.rect(rectSalir.x, rectSalir.y, rectSalir.width, rectSalir.height);

            shapeRenderer.end();
            batch.begin();

            fuenteMenu.setColor(Color.RED);
            fuenteMenu.getData().setScale(2.2f);
            String textoMenu = "Area 67";
            layout.setText(fuenteMenu, textoMenu);
            float xMenu = (camera.viewportWidth - layout.width) / 2f;
            fuenteMenu.draw(batch, textoMenu, xMenu, 460);

            fuenteMenu.getData().setScale(1.3f);
            fuenteMenu.setColor(Color.RED);

            String textoPlay = "Jugar";
            layout.setText(fuenteMenu, textoPlay);
            fuenteMenu.draw(batch, textoPlay, rectPlay.x + (rectPlay.width - layout.width) / 2f, rectPlay.y + 32f);

            fuenteMenu.setColor(hayPartida ? Color.WHITE : Color.LIGHT_GRAY);
            String textoCargar = "Cargar partida";
            layout.setText(fuenteMenu, textoCargar);
            fuenteMenu.draw(batch, textoCargar, rectCargar.x + (rectCargar.width - layout.width) / 2f, rectCargar.y + 32f);

            fuenteMenu.setColor(Color.RED);
            String textoConfig = "Opciones";
            layout.setText(fuenteMenu, textoConfig);
            fuenteMenu.draw(batch, textoConfig, rectConfig.x + (rectConfig.width - layout.width) / 2f, rectConfig.y + 32f);

            String textoSalir = "Salir";
            layout.setText(fuenteMenu, textoSalir);
            fuenteMenu.draw(batch, textoSalir, rectSalir.x + (rectSalir.width - layout.width) / 2f, rectSalir.y + 32f);

            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                batch.end();
                return 1;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
                batch.end();
                return 2;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3) && hayPartida) {
                batch.end();
                return 3;
            }

            if (Gdx.input.justTouched()) {
                Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                camera.unproject(touchPos);

                float mouseX = touchPos.x;
                float mouseY = touchPos.y;

                if (rectPlay.contains(mouseX, mouseY)) {
                    if (sonidoSeleccion != null) {
                        sonidoSeleccion.play(1.0f);
                    }
                    batch.end();
                    return 1;
                } else if (rectCargar.contains(mouseX, mouseY) && hayPartida) {
                    if (sonidoSeleccion != null) {
                        sonidoSeleccion.play(1.0f);
                    }
                    batch.end();
                    return 3;
                } else if (rectConfig.contains(mouseX, mouseY)) {
                    if (sonidoSeleccion != null) {
                        sonidoSeleccion.play(1.0f);
                    }
                    batch.end();
                    return 2;
                } else if (rectSalir.contains(mouseX, mouseY)) {
                    if (sonidoSeleccion != null) {
                        sonidoSeleccion.play(1.0f);
                    }
                    Gdx.app.exit();
                }
            }
        }

        batch.end();
        return 0;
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