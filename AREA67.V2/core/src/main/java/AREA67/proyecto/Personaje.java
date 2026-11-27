package AREA67.proyecto;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Personaje {

    private Vector2 posicion;
    public static float velocidadMovimiento = 200f;
    private boolean mirandoDerecha;
    private boolean seEstaMoviendo;

    private Texture sheetSoldado;
    private Animation<TextureRegion> animacionCaminar;
    private TextureRegion frameEstatico;
    private TextureRegion frameActual;
    private float stateTime;

    // Destello blanco y negro puro por impacto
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

    private Vector2 direccionMirada = new Vector2(1, 0); // Por defecto mira a la derecha

    GestorVida salud = new GestorVida(100);
    GestorExperiencia exp = new GestorExperiencia();
    Recolector recolector = new Recolector(70f);
    Arma[] arsenal = new Arma[5];
    private float multiplicadorDañoRecibido = 1.0f;
    private int contadorReducionDano = 0;

    public Personaje() {
        this(400, 300, null);
    }

    public Personaje(float xInicial, float yInicial, Texture texturaBala) {
        this.posicion = new Vector2(xInicial, yInicial);
        this.mirandoDerecha = true;
        this.seEstaMoviendo = false;
        this.stateTime = 0f;

        sheetSoldado = new Texture(Gdx.files.internal("donpollo_derecha.png"));
        int anchoSoldado = sheetSoldado.getWidth() / 3;
        TextureRegion[][] matrizCortes = TextureRegion.split(sheetSoldado, anchoSoldado, sheetSoldado.getHeight());

        TextureRegion[] framesCaminar = new TextureRegion[3];
        for (int i = 0; i < 3; i++) {
            framesCaminar[i] = matrizCortes[0][i];
        }

        frameEstatico = framesCaminar[0];
        animacionCaminar = new Animation<TextureRegion>(0.15f, framesCaminar);
        frameActual = frameEstatico;

        if (texturaBala != null) {
            this.arsenal[0] = new Fusil(texturaBala);
        }
    }

    private static ShaderProgram obtenerShaderByN() {
        if (shaderByN == null) {
            ShaderProgram.pedantic = false;
            shaderByN = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER_BYN);
            if (!shaderByN.isCompiled()) {
                System.err.println("Error compilando shader ByN Personaje: " + shaderByN.getLog());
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

    public void activarDestelloByN() {
        this.tiempoDestelloByN = DURACION_DESTELLO_BYN;
    }

    public void actualizar(float deltaTime, Array<Enemigos> listaEnemigos, Array<Proyectil> listaProyectiles, Array<Jefe> listaJefes) {
        procesarEntrada(deltaTime);

        if (tiempoDestelloByN > 0f) {
            tiempoDestelloByN = Math.max(0f, tiempoDestelloByN - deltaTime);
        }

        salud.actualizar(deltaTime);
        recolector.actualizar(deltaTime);

        if (seEstaMoviendo) {
            stateTime += deltaTime;
            frameActual = animacionCaminar.getKeyFrame(stateTime, true);
        } else {
            stateTime = 0f;
            frameActual = frameEstatico;
        }

        if (mirandoDerecha && frameActual.isFlipX()) {
            frameActual.flip(true, false);
        } else if (!mirandoDerecha && !frameActual.isFlipX()) {
            frameActual.flip(true, false);
        }

        float centroX = getCentroX();
        float centroY = getCentroY();
        float ancho = frameActual.getRegionWidth();
        float alto = frameActual.getRegionHeight();
        for (Arma arma : arsenal) {
            if (arma != null) {
                if (arma instanceof Fusil) {
                    ((Fusil) arma).setDireccion(direccionMirada);
                } else if (arma instanceof ArmaLanzallamas) {
                    ((ArmaLanzallamas) arma).setDireccion(direccionMirada);
                }

                if (arma instanceof ArmaCuchillo) {
                    ((ArmaCuchillo) arma).actualizarConJefes(deltaTime, posicion.x, posicion.y, ancho, alto, listaEnemigos, listaJefes, listaProyectiles);
                } else if (arma instanceof Molotov) {
                    ((Molotov) arma).actualizarConJefes(deltaTime, posicion.x, posicion.y, ancho, alto, listaEnemigos, listaJefes, listaProyectiles);
                } else {
                    arma.actualizar(deltaTime, centroX, centroY, listaEnemigos, listaProyectiles);
                }
            }
        }
    }

    public void curarAlMaximo() {
        if (salud != null) {
            salud.curar(99999);
        }
    }

    public int getContadorReducionDano() {
        return contadorReducionDano;
    }

    public void incrementarContadorReducionDano() {
        this.contadorReducionDano++;
    }

    public void aplicarReducionDano(float porcentaje) {
        this.multiplicadorDañoRecibido -= porcentaje;
        if (this.multiplicadorDañoRecibido < 0.7f) {
            this.multiplicadorDañoRecibido = 0.7f;
        }
    }

    private void procesarEntrada(float deltaTime) {
        float speed = velocidadMovimiento * deltaTime;
        seEstaMoviendo = false;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) { posicion.y += speed; seEstaMoviendo = true; direccionMirada.set(0, 1); }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) { posicion.y -= speed; seEstaMoviendo = true; direccionMirada.set(0, -1); }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) { posicion.x -= speed; seEstaMoviendo = true; mirandoDerecha = false; direccionMirada.set(-1, 0); }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) { posicion.x += speed; seEstaMoviendo = true; mirandoDerecha = true; direccionMirada.set(1, 0); }
    }

    public void dibujar(SpriteBatch batch) {
        if (frameActual != null) {
            boolean aplicarByN = tiempoDestelloByN > 0f;
            ShaderProgram shaderAnterior = null;

            if (aplicarByN) {
                ShaderProgram shader = obtenerShaderByN();
                if (shader != null) {
                    shaderAnterior = batch.getShader();
                    batch.setShader(shader);
                }
            }

            batch.draw(frameActual, posicion.x, posicion.y);

            if (aplicarByN) {
                batch.setShader(shaderAnterior);
                if (shaderAnterior == null) {
                    batch.setColor(Color.WHITE);
                }
            }
        }
    }

    public void dibujarUI(ShapeRenderer shapeRenderer) {
        float anchoMaximo = 50f;
        float offsetY = getAlto() + 10f;
        float altoBarra = 6f;
        float barraX = getCentroX() - (anchoMaximo / 2f);
        float barraY = posicion.y + offsetY;
        float separacion = 14f;

        float expActual = exp.getXpActual();
        float expMax = exp.getXpRequeridaActual();
        float porcentajeExp = Math.min(1f, expActual / expMax);

        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(barraX, barraY + separacion, anchoMaximo, altoBarra);

        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(barraX, barraY + separacion, anchoMaximo * porcentajeExp, altoBarra);

        float porcentajeVida = (float) salud.getVidaActual() / salud.getVidaMaxima();
        float anchoActual = anchoMaximo * porcentajeVida;

        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(barraX, barraY, anchoMaximo, altoBarra);

        if (anchoActual > 0) {
            shapeRenderer.setColor(Color.GREEN);
            shapeRenderer.rect(barraX, barraY, anchoActual, altoBarra);
        }
    }

    public void recibirDano(int danoBase) {
        if (danoBase <= 0 || salud == null) {
            return;
        }

        int vidaAntes = salud.getVidaActual();
        int dañoFinal = (int) (danoBase * multiplicadorDañoRecibido);

        if (dañoFinal < 1) {
            dañoFinal = 1;
        }

        salud.aplicardano(dañoFinal);

        if (salud.getVidaActual() < vidaAntes) {
            activarDestelloByN();
        }
    }

    public boolean estaMuerto() {
        return salud.getVidaActual() <= 0;
    }

    public float getX() { return posicion.x; }
    public float getY() { return posicion.y; }
    public void setX(float x) { this.posicion.x = x; }
    public void setY(float y) { this.posicion.y = y; }

    public float getAncho() { return frameActual != null ? frameActual.getRegionWidth() : 0; }
    public float getAlto() { return frameActual != null ? frameActual.getRegionHeight() : 0; }

    public float getCentroX() { return posicion.x + (getAncho() / 2f); }
    public float getCentroY() { return posicion.y + (getAlto() / 2f); }

    public float getVelocidadMovimiento() { return velocidadMovimiento; }
    public GestorVida getSalud() { return salud; }
    public GestorVida getGestorVida() { return salud; }
    public GestorExperiencia getGestorExperiencia() { return exp; }
    public Recolector getRecolector() { return recolector; }
    public Arma[] getArsenal() { return arsenal; }

    public void dispose() {
        if (sheetSoldado != null) {
            sheetSoldado.dispose();
        }
        disposeShader();
    }

    public void setVelocidadMovimiento(float velocidadMovimiento2) {
        velocidadMovimiento = velocidadMovimiento2;
    }
}