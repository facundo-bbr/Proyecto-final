package AREA67.proyecto;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Jefe {
    private float x, y;
    private float velocidad = 80f;
    private int vida = 1500;
    private int dañoAtaque = 30;
    protected float tiempoDesdeUltimoImpacto = 0f;
    protected static final float COOLDOWN_DANIO = 0.3f;

    // Estado para el cambio temporal a blanco y negro al recibir daño
    protected float tiempoFlashBlancoYNegro = 0f;
    protected static final float DURACION_FLASH_BLANCO_Y_NEGRO = 0.1f;

    private static ShaderProgram shaderBlancoYNegro;

    private Rectangle bounds;
    private boolean muerto = false;

    private Animation<TextureRegion> animacionCaminar;
    private Animation<TextureRegion> animacionAtaque;
    private float tiempoEstado = 0f;

    private boolean atacando = false;
    private float temporizadorAtaque = 0f;
    private float cooldownAtaque = 3.0f;
    private float distanciaIdeal = 100f;

    private static ShaderProgram obtenerShaderBlancoYNegro() {
        if (shaderBlancoYNegro == null) {
            String vertexShader =
                "attribute vec4 " + ShaderProgram.POSITION_ATTRIBUTE + ";\n" +
                "attribute vec4 " + ShaderProgram.COLOR_ATTRIBUTE + ";\n" +
                "attribute vec2 " + ShaderProgram.TEXCOORD_ATTRIBUTE + "0;\n" +
                "uniform mat4 u_projTrans;\n" +
                "varying vec4 v_color;\n" +
                "varying vec2 v_texCoords;\n" +
                "void main() {\n" +
                "   v_color = " + ShaderProgram.COLOR_ATTRIBUTE + ";\n" +
                "   v_texCoords = " + ShaderProgram.TEXCOORD_ATTRIBUTE + "0;\n" +
                "   gl_Position = u_projTrans * " + ShaderProgram.POSITION_ATTRIBUTE + ";\n" +
                "}\n";

            String fragmentShader =
                "#ifdef GL_ES\n" +
                "precision mediump float;\n" +
                "#endif\n" +
                "varying vec4 v_color;\n" +
                "varying vec2 v_texCoords;\n" +
                "uniform sampler2D u_texture;\n" +
                "void main() {\n" +
                "   vec4 texColor = texture2D(u_texture, v_texCoords) * v_color;\n" +
                "   float gris = dot(texColor.rgb, vec3(0.299, 0.587, 0.114));\n" +
                "   gris = clamp((gris - 0.5) * 1.8 + 0.55, 0.0, 1.0);\n" +
                "   gl_FragColor = vec4(gris, gris, gris, texColor.a);\n" +
                "}\n";

            ShaderProgram.pedantic = false;
            shaderBlancoYNegro = new ShaderProgram(vertexShader, fragmentShader);
            if (!shaderBlancoYNegro.isCompiled()) {
                throw new IllegalStateException("Error compilando shader blanco y negro en Jefe: " + shaderBlancoYNegro.getLog());
            }
        }
        return shaderBlancoYNegro;
    }

    public Jefe(Array<TextureRegion> framesCaminar, Array<TextureRegion> framesAtaque, float x, float y) {
        this.x = x;
        this.y = y;
        this.bounds = new Rectangle(x, y, 96, 96);

        animacionCaminar = new Animation<TextureRegion>(0.15f, framesCaminar, Animation.PlayMode.LOOP);
        animacionAtaque = new Animation<TextureRegion>(0.1f, framesAtaque, Animation.PlayMode.NORMAL);
    }

    public void actualizar(float deltaTime, float jugadorX, float jugadorY, Personaje jugador) {
        tiempoEstado += deltaTime;
        if (tiempoDesdeUltimoImpacto > 0) {
            tiempoDesdeUltimoImpacto -= deltaTime;
        }
        if (tiempoFlashBlancoYNegro > 0f) {
            tiempoFlashBlancoYNegro = Math.max(0f, tiempoFlashBlancoYNegro - deltaTime);
        }
        bounds.setPosition(x, y);

        if (muerto) return;

        float distanciaAlJugador = Vector2.dst(x, y, jugadorX, jugadorY);

        if (atacando) {
            if (animacionAtaque.isAnimationFinished(tiempoEstado)) {
                atacando = false;
                tiempoEstado = 0f;
            }
        } else {
            if (distanciaAlJugador > distanciaIdeal) {
                float angulo = (float) Math.atan2(jugadorY - y, jugadorX - x);
                x += Math.cos(angulo) * velocidad * deltaTime;
                y += Math.sin(angulo) * velocidad * deltaTime;
            }

            float rangoParaAtacar = 160f;

            if (distanciaAlJugador <= rangoParaAtacar) {
                temporizadorAtaque += deltaTime;
                if (temporizadorAtaque >= cooldownAtaque) {
                    iniciarAtaque(jugadorX, jugadorY, jugador, distanciaAlJugador);
                    temporizadorAtaque = 0f;
                }
            }
        }
    }

    public void activarFlashBlancoYNegro() {
        this.tiempoFlashBlancoYNegro = DURACION_FLASH_BLANCO_Y_NEGRO;
    }

    private void iniciarAtaque(float jugadorX, float jugadorY, Personaje jugador, float distanciaAlJugador) {
        atacando = true;
        tiempoEstado = 0f;

        System.out.println("¡El Jefe prepara una Onda Expansiva!");

        float radioOndaExpansiva = 160f;
        if (distanciaAlJugador <= radioOndaExpansiva) {
            jugador.recibirDano(dañoAtaque);
            System.out.println("¡La onda expansiva golpeó al jugador!");
        }
    }

    public void recibirDano(int cantidad) {
        if (muerto) return;

        if (tiempoDesdeUltimoImpacto > 0) {
            return;
        }

        if (cantidad > 0) {
            vida = Math.max(0, vida - cantidad);
            tiempoDesdeUltimoImpacto = COOLDOWN_DANIO;
            activarFlashBlancoYNegro();

            System.out.println("¡Jefe recibió " + cantidad + " de daño! Vida restante: " + vida);

            if (vida <= 0) {
                muerto = true;
                System.out.println("¡El Jefe ha sido derrotado!");
            }
        }
    }

    public void dibujar(SpriteBatch batch) {
        TextureRegion frameActual;

        if (atacando) {
            frameActual = animacionAtaque.getKeyFrame(tiempoEstado, false);
        } else {
            frameActual = animacionCaminar.getKeyFrame(tiempoEstado, true);
        }

        boolean usarBlancoYNegro = tiempoFlashBlancoYNegro > 0f;
        if (usarBlancoYNegro) {
            batch.setShader(obtenerShaderBlancoYNegro());
        }

        batch.draw(frameActual, x, y, bounds.width, bounds.height);

        if (usarBlancoYNegro) {
            batch.setShader(null);
        }
    }

    public static void liberarShaderBlancoYNegro() {
        if (shaderBlancoYNegro != null) {
            shaderBlancoYNegro.dispose();
            shaderBlancoYNegro = null;
        }
    }

    public void dibujarOndaExpansiva(ShapeRenderer shapeRenderer) {
        if (atacando) {
            float duracionTotal = animacionAtaque.getAnimationDuration();
            float progreso = Math.min(tiempoEstado / duracionTotal, 1.0f);

            float radioMaximo = 160f;
            float radioActual = radioMaximo * progreso;

            shapeRenderer.setColor(1f, 0.2f, 0.2f, 0.6f * (1.0f - progreso));

            float centroX = x + (bounds.width / 2f);
            float centroY = y + (bounds.height / 2f);

            shapeRenderer.circle(centroX, centroY, radioActual);
        }
    }

    public boolean estaMuerto() {
        return muerto;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getVelocidad() { return velocidad; }
    public int getVida() { return vida; }
    public int getDanoAtaque() { return dañoAtaque; }
    public boolean isAtacando() { return atacando; }
    public float getTemporizadorAtaque() { return temporizadorAtaque; }
    public float getTiempoEstado() { return tiempoEstado; }

    public void setEstadoGuardado(
            float x, float y, int vida, float velocidad, int danoAtaque,
            boolean atacando, float temporizadorAtaque, float tiempoEstado
    ) {
        this.x = x;
        this.y = y;
        this.vida = vida;
        this.muerto = vida <= 0;
        this.velocidad = velocidad;
        this.dañoAtaque = danoAtaque;
        this.atacando = atacando;
        this.temporizadorAtaque = temporizadorAtaque;
        this.tiempoEstado = tiempoEstado;
        this.bounds.setPosition(x, y);
    }
}