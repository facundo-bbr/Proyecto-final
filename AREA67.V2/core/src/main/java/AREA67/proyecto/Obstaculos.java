package AREA67.proyecto;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Rectangle;
import java.util.Random;

public class Obstaculos {
    private float x, y;
    private int vida;
    private int vidaMaxima;
    private Texture textura;
    private boolean destruido;
    private static final Random random = new Random();
    private float tiempoDesdeUltimoImpacto = 0f;
    private static final float COOLDOWN_DANIO = 0.4f;

    // Destello blanco y negro por impacto
    private float tiempoDestelloByN = 0f;
    private static final float DURACION_DESTELLO_BYN = 0.12f;
    private static ShaderProgram shaderByN;

    private static final String VERTEX_SHADER =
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

    private static final String FRAGMENT_SHADER_BYN =
            "#ifdef GL_ES\n" +
            "precision mediump float;\n" +
            "#endif\n" +
            "varying vec4 v_color;\n" +
            "varying vec2 v_texCoords;\n" +
            "uniform sampler2D u_texture;\n" +
            "void main() {\n" +
            "   vec4 texColor = texture2D(u_texture, v_texCoords);\n" +
            "   float lum = dot(texColor.rgb, vec3(0.299, 0.587, 0.114));\n" +
            "   float altoContraste = step(0.45, lum);\n" +
            "   vec3 byN = vec3(altoContraste);\n" +
            "   gl_FragColor = vec4(byN * texColor.a, texColor.a) * v_color.a;\n" +
            "}\n";

    public Obstaculos(float x, float y, Texture textura, int vidaInicial) {
        this.x = x;
        this.y = y;
        this.textura = textura;
        this.vidaMaxima = vidaInicial;
        this.vida = vidaInicial;
        this.destruido = false;
    }

    private static ShaderProgram obtenerShaderByN() {
        if (shaderByN == null) {
            ShaderProgram.pedantic = false;
            shaderByN = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER_BYN);
            if (!shaderByN.isCompiled()) {
                System.err.println("Error compilando shader ByN Obstaculos: " + shaderByN.getLog());
            }
        }
        return (shaderByN != null && shaderByN.isCompiled()) ? shaderByN : null;
    }

    public static void disposeShader() {
        if (shaderByN != null) {
            shaderByN.dispose();
            shaderByN = null;
        }
    }

    public void actualizar(float deltaTime) {
        if (tiempoDesdeUltimoImpacto > 0) {
            tiempoDesdeUltimoImpacto -= deltaTime;
        }
        if (tiempoDestelloByN > 0) {
            tiempoDestelloByN = Math.max(0f, tiempoDestelloByN - deltaTime);
        }
    }

    public void recibirDano(int cantidad) {
        if (destruido) return;

        if (tiempoDesdeUltimoImpacto > 0) return;

        vida -= cantidad;
        tiempoDesdeUltimoImpacto = COOLDOWN_DANIO;
        tiempoDestelloByN = DURACION_DESTELLO_BYN;

        if (vida <= 0) {
            vida = 0;
            destruido = true;
        }
    }

    public boolean estaDestruido() {
        return destruido;
    }

    public ObjetoSuelo soltarObjeto() {
        if (!destruido) return null;

        String[] tiposPosibles = { "GEMA_EXPERIENCIA", "CURACION", "COFRE_TESORO", "IMAN" };
        String tipoSeleccionado = tiposPosibles[random.nextInt(tiposPosibles.length)];

        int valorAsignado = 10;
        String varianteAsignada = "NORMAL";
        float probabilidad = random.nextFloat();

        switch (tipoSeleccionado) {
            case "GEMA_EXPERIENCIA":
                if (probabilidad < 0.15f) {
                    varianteAsignada = "ROJA";
                    valorAsignado = 50;
                } else if (probabilidad < 0.50f) {
                    varianteAsignada = "VERDE";
                    valorAsignado = 25;
                } else {
                    varianteAsignada = "AZUL";
                    valorAsignado = 10;
                }
                break;

            case "CURACION":
                if (random.nextFloat() < 0.6f) {
                    varianteAsignada = "POLLO";
                    valorAsignado = 30;
                } else {
                    varianteAsignada = "QUESO";
                    valorAsignado = 50;
                }
                break;

            case "COFRE_TESORO":
                varianteAsignada = "UNICO";
                valorAsignado = 1;
                break;

            case "IMAN":
                varianteAsignada = "NORMAL";
                valorAsignado = 5;
                break;
        }

        float centroX = x + (getAncho() / 2f);
        float centroY = y + (getAlto() / 2f);

        return new ObjetoSuelo(centroX, centroY, tipoSeleccionado, valorAsignado, varianteAsignada);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, getAncho(), getAlto());
    }

    public void dibujar(SpriteBatch batch) {
        if (destruido || textura == null) return;

        boolean aplicarByN = tiempoDestelloByN > 0f;
        ShaderProgram shaderAnterior = null;

        if (aplicarByN) {
            ShaderProgram shader = obtenerShaderByN();
            if (shader != null) {
                shaderAnterior = batch.getShader();
                batch.setShader(shader);
            }
        }

        batch.draw(textura, x, y);

        if (aplicarByN && shaderAnterior != null) {
            batch.setShader(shaderAnterior);
        } else if (aplicarByN) {
            batch.setShader(null);
            batch.setColor(Color.WHITE);
        }
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getAncho() { return textura != null ? textura.getWidth() : 32f; }
    public float getAlto() { return textura != null ? textura.getHeight() : 32f; }

    public int getVida() {
        return vida;
    }
}