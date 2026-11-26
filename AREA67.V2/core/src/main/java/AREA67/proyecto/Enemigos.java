package AREA67.proyecto;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Enemigos {
    protected Vector2 posicion;
    protected float velocidad;
    protected int vida;
    protected int vidaMaxima;

    protected Animation<TextureRegion> animacion;
    protected float stateTime;
    protected boolean mirandoDerecha = true;
    protected float tiempoDesdeUltimoImpacto = 0f;
    protected static final float COOLDOWN_DANIO = 0.3f;

    // Estado para el cambio temporal a blanco y negro al recibir daño
    protected float tiempoFlashBlancoYNegro = 0f;
    protected static final float DURACION_FLASH_BLANCO_Y_NEGRO = 0.1f;

    private static ShaderProgram shaderBlancoYNegro;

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

            // Escala de grises real sin color + contraste marcado para que se note el impacto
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
                throw new IllegalStateException("Error compilando shader blanco y negro: " + shaderBlancoYNegro.getLog());
            }
        }
        return shaderBlancoYNegro;
    }

    public Enemigos(TextureRegion[] framesOriginales, float jugadorX, float jugadorY, int vidaInicial, float velocidadInicial) {
        this.vida = vidaInicial;
        this.vidaMaxima = vidaInicial;
        this.velocidad = velocidadInicial;

        TextureRegion[] misFrames = new TextureRegion[framesOriginales.length];
        for (int i = 0; i < framesOriginales.length; i++) {
            misFrames[i] = new TextureRegion(framesOriginales[i]);
        }

        this.animacion = new Animation<TextureRegion>(0.15f, misFrames);
        this.stateTime = 0f;

        float angulo = MathUtils.random(0f, MathUtils.PI2);
        float distancia = MathUtils.random(500f, 700f);

        float spawnX = jugadorX + MathUtils.cos(angulo) * distancia;
        float spawnY = jugadorY + MathUtils.sin(angulo) * distancia;

        this.posicion = new Vector2(spawnX, spawnY);
    }

    public void actualizar(float delta) {
        if (tiempoDesdeUltimoImpacto > 0) {
            tiempoDesdeUltimoImpacto -= delta;
        }

        if (tiempoFlashBlancoYNegro > 0f) {
            tiempoFlashBlancoYNegro = Math.max(0f, tiempoFlashBlancoYNegro - delta);
        }

        stateTime += delta;
    }

    public void activarFlashBlancoYNegro() {
        this.tiempoFlashBlancoYNegro = DURACION_FLASH_BLANCO_Y_NEGRO;
    }

    public void perseguir(float objetivoX, float objetivoY, float delta, com.badlogic.gdx.utils.Array<Enemigos> todosLosEnemigos) {
        TextureRegion frameActual = animacion.getKeyFrame(stateTime, true);
        float centroEnemigoX = posicion.x + (frameActual.getRegionWidth() / 2f);
        float centroEnemigoY = posicion.y + (frameActual.getRegionHeight() / 2f);

        float dx = objetivoX - centroEnemigoX;
        float dy = objetivoY - centroEnemigoY;
        float distanciaAlJugador = (float) Math.sqrt(dx * dx + dy * dy);

        float movimientoX = 0;
        float movimientoY = 0;

        float distanciaMinimaJugador = 40f;
        if (distanciaAlJugador > distanciaMinimaJugador) {
            if (distanciaAlJugador > 0) {
                movimientoX += (dx / distanciaAlJugador) * velocidad;
                movimientoY += (dy / distanciaAlJugador) * velocidad;
            }
        }

        float fuerzaSeparacionX = 0;
        float fuerzaSeparacionY = 0;
        float radioSeparacion = 30f;

        for (int i = 0; i < todosLosEnemigos.size; i++) {
            Enemigos otro = todosLosEnemigos.get(i);
            if (otro == this) continue;

            float otroCentroX = otro.getX() + (otro.getBounds().width / 2f);
            float otroCentroY = otro.getY() + (otro.getBounds().height / 2f);

            float distX = centroEnemigoX - otroCentroX;
            float distY = centroEnemigoY - otroCentroY;
            float distanciaEntreEnemigos = (float) Math.sqrt(distX * distX + distY * distY);

            if (distanciaEntreEnemigos < radioSeparacion && distanciaEntreEnemigos > 0) {
                fuerzaSeparacionX += (distX / distanciaEntreEnemigos) * (radioSeparacion - distanciaEntreEnemigos);
                fuerzaSeparacionY += (distY / distanciaEntreEnemigos) * (radioSeparacion - distanciaEntreEnemigos);
            }
        }

        float velocidadFinalX = movimientoX + (fuerzaSeparacionX * 3f);
        float velocidadFinalY = movimientoY + (fuerzaSeparacionY * 3f);

        posicion.x += velocidadFinalX * delta;
        posicion.y += velocidadFinalY * delta;

        if (dx > 0) {
            mirandoDerecha = true;
        } else if (dx < 0) {
            mirandoDerecha = false;
        }
    }

    public void dibujar(SpriteBatch batch) {
        TextureRegion frameActual = animacion.getKeyFrame(stateTime, true);

        if (mirandoDerecha && frameActual.isFlipX()) {
            frameActual.flip(true, false);
        } else if (!mirandoDerecha && !frameActual.isFlipX()) {
            frameActual.flip(true, false);
        }

        boolean usarBlancoYNegro = tiempoFlashBlancoYNegro > 0f;
        if (usarBlancoYNegro) {
            batch.setShader(obtenerShaderBlancoYNegro());
        }

        batch.draw(frameActual, posicion.x, posicion.y);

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

    public float getX() {
        return posicion.x;
    }

    public float getY() {
        return posicion.y;
    }

    public boolean estaMuerto() {
        return vida <= 0;
    }

    public void recibirDano(int cantidad) {
        if (estaMuerto()) return;

        if (tiempoDesdeUltimoImpacto > 0) return;

        if (cantidad > 0 && vida > 0) {
            vida = Math.max(0, vida - cantidad);
            tiempoDesdeUltimoImpacto = COOLDOWN_DANIO;
            activarFlashBlancoYNegro();
        }
    }

    public Rectangle getBounds() {
        TextureRegion frameActual = animacion.getKeyFrame(stateTime, true);
        float ancho = frameActual.getRegionWidth();
        float alto = frameActual.getRegionHeight();

        return new Rectangle(posicion.x, posicion.y, ancho, alto);
    }

    public void setPosicionExacta(float x, float y) {
        this.posicion.set(x, y);
    }

    public int getVida() { return vida; }
    public void setVida(int vida) { this.vida = vida; }

    public int getVidaMaxima() { return vidaMaxima; }
    public void setVidaMaxima(int vidaMaxima) { this.vidaMaxima = vidaMaxima; }

    public float getVelocidad() { return velocidad; }
    public void setVelocidad(float velocidad) { this.velocidad = velocidad; }

    public boolean isMirandoDerecha() { return mirandoDerecha; }
    public void setMirandoDerecha(boolean mirandoDerecha) { this.mirandoDerecha = mirandoDerecha; }
}