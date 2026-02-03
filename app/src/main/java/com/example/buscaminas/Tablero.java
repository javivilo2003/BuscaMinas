package com.example.buscaminas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

public class Tablero extends View {
    // La interfaz actua como conector de el Tablero con el MainActivity asi sabe cuando ganaste o cuando perdiste
    public interface OnGameEventListener {
        void onGameLost();
        void onGameWon();
    }
    private OnGameEventListener listener;

    public void setOnGameEventListener(OnGameEventListener l) {
        this.listener = l;
    }

    private Casilla[][] casillas;
    private final int side = 8; //Dimensiones del tablero ya que no tiene niveles es un solo nivel

    //Controla que el juego esta activo y se pueda jugar. Inicia
    // en false ya que debemos de darle al boton de iniciar para que el cronometro empieze y podamos
    // empezar a destapar casillas
    private boolean active = false;
    private Paint paintText, paintLine, paintRectFallback;
    //Imagen drawable original y a escala de dimension de celdas
    private Bitmap bmpBombaOriginal, bmpBombaEscala;
    private Bitmap bmpTapaOriginal, bmpTapaEscala;
    private Bitmap bmpBanderaOriginal, bmpBanderaEscala;
    private GestureDetector gestureDetector; //Determina si un clic es largo o corto

    public Tablero(Context context, AttributeSet attrs) {
        super(context, attrs);

        // Inicializamos GestureDetector para detectar si al presionar es un LongClic o un simple Clic
        gestureDetector = new GestureDetector(context, new GestureListener());

        // Carga las imagenes del drawable para pintar las celdas
        bmpBombaOriginal = BitmapFactory.decodeResource(getResources(), R.drawable.bomba);
        bmpTapaOriginal = BitmapFactory.decodeResource(getResources(), R.drawable.casilla_tapada);
        bmpBanderaOriginal = BitmapFactory.decodeResource(getResources(), R.drawable.bandera);

        // Variables para dibujar el tablero
        paintLine = new Paint();
        paintLine.setColor(Color.BLACK);
        paintLine.setStyle(Paint.Style.STROKE);

        paintRectFallback = new Paint();
        paintRectFallback.setColor(Color.GRAY);

        paintText = new Paint();
        paintText.setColor(Color.BLACK);
        paintText.setTextSize(40);
        paintText.setFakeBoldText(true);
        paintText.setTextAlign(Paint.Align.CENTER);

        //Inicia la matriz para el tablero
        casillas = new Casilla[side][side];
        for (int i = 0; i < side; i++) {
            for (int j = 0; j < side; j++) {
                casillas[i][j] = new Casilla();
            }
        }

        // Inicia la logica del juego
        iniciarJuego();
    }

    //Recorre el tablero(matriz) y limpia poniendolo toddo en false
    public void iniciarJuego() {
        // Reset Logic
        for (int i = 0; i < side; i++) {
            for (int j = 0; j < side; j++) {
                casillas[i][j].contenido = 0;
                casillas[i][j].destapado = false;
                casillas[i][j].esBandera = false;
            }
        }

        //Pone las Minas
        int minas = 10;
        for (int i = 0; i < minas; i++) {
            int row = (int) (Math.random() * side);
            int col = (int) (Math.random() * side);
            if(casillas[row][col].contenido == 80) {
                i--; // Try again
            } else {
                casillas[row][col].contenido = 80; // 80 = Bomb
            }
        }

        //Recorre cada celda que no es bomba. Llama a contarMinas,
        // que revisa las 8 celdas vecinas (arriba, abajo, diagonales).
        // Si ve un 80 (bomba), suma 1 al contador.
        for (int i = 0; i < side; i++) {
            for (int j = 0; j < side; j++) {
                if (casillas[i][j].contenido != 80) {
                    casillas[i][j].contenido = contarMinas(i, j);
                }
            }
        }
        invalidate();
    }

    //Cuenta las minas/bombas alrededor de la casilla que marcaste
    private int contarMinas(int row, int col) {
        int cuenta = 0;
        for (int i = -1; i <= 1; i++) {
            for (int k = -1; k <= 1; k++) {
                int r = row + i;
                int c = col + k;
                if (r >= 0 && r < side && c >= 0 && c < side) {
                    if (casillas[r][c].contenido == 80) cuenta++;
                }
            }
        }
        return cuenta;
    }

    private void checkGameWin() {
        if (!active) return;

        int revealedCount = 0;
        int correctFlagCount = 0;
        int totalMines = 10;
        int totalCells = side * side;

        for (int i = 0; i < side; i++) {
            for (int j = 0; j < side; j++) {
                if (casillas[i][j].destapado) {
                    revealedCount++;
                }
                // Revisa si la casilla con bandera realmente tiene una bomba debajo
                if (casillas[i][j].esBandera && casillas[i][j].contenido == 80) {
                    correctFlagCount++;
                }
            }
        }
        // Condicion 1: Todas las celdas sin bombas han sido reveladas
        boolean allSafeRevealed = (revealedCount == (totalCells - totalMines));

        // Condicion 2: Todas las bombas han sido seleccionadas como banderas
        boolean allMinesFlagged = (correctFlagCount == totalMines);

        if (allSafeRevealed || allMinesFlagged) {
            active = false; // Para el juego
            if (listener != null) listener.onGameWon(); // Salta ganador
        }
    }



    //MainActivity llama el metodo cuando el cronometro llega a 0
    public void finalizarPorTiempo() {
        if (active) {
            active = false;
            revelarTodo();
            invalidate();
            Toast.makeText(getContext(), "Time's Up!", Toast.LENGTH_LONG).show();
        }
    }

    // MainActivity llama a este metodo para bloquear al usuario de empezar la partida
    public void setBloqueado(boolean bloqueado) {
        this.active = !bloqueado;
    }


    // Adapta las imagenes y el dibujo al tamaño de la pantalla
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        int cellWidth = w / side;

        // Hace la imagen del drawable a escala de las celdas para que se vean bien en el juego
        if (bmpBombaOriginal != null)
            bmpBombaEscala = Bitmap.createScaledBitmap(bmpBombaOriginal, cellWidth, cellWidth, false);
        if (bmpTapaOriginal != null)
            bmpTapaEscala = Bitmap.createScaledBitmap(bmpTapaOriginal, cellWidth, cellWidth, false);
        if (bmpBanderaOriginal != null)
            bmpBanderaEscala = Bitmap.createScaledBitmap(bmpBanderaOriginal, cellWidth, cellWidth, false);

        for (int i = 0; i < side; i++) {
            for (int j = 0; j < side; j++) {
                casillas[i][j].fijarxy(j * cellWidth, i * cellWidth, cellWidth);
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        //Recorre la matriz
        for (int i = 0; i < side; i++) {
            for (int j = 0; j < side; j++) {
                Casilla c = casillas[i][j];

                // Si esta tapada dibuja la imagen de casilla tapada
                if (!c.destapado) {
                    if (bmpTapaEscala != null) {
                        canvas.drawBitmap(bmpTapaEscala, c.x, c.y, null);
                    } else {
                        canvas.drawRect(c.x, c.y, c.x+c.ancho, c.y+c.ancho, paintRectFallback);
                    }

                    // Dibuja la banderita arriba
                    if (c.esBandera && bmpBanderaEscala != null) {
                        canvas.drawBitmap(bmpBanderaEscala, c.x, c.y, null);
                    }
                }
                // Revela la celda
                else {
                    // Color de tabla
                    Paint bgPaint = new Paint();
                    bgPaint.setColor(Color.LTGRAY);
                    canvas.drawRect(c.x, c.y, c.x + c.ancho, c.y + c.ancho, bgPaint);
                    canvas.drawRect(c.x, c.y, c.x + c.ancho, c.y + c.ancho, paintLine);

                    // Si revela y es BOMBA
                    if (c.contenido == 80) {

                        if (bmpBombaEscala != null) canvas.drawBitmap(bmpBombaEscala, c.x, c.y, null);

                        //Si no es Bomba pero tiene alguna cerca y tiene numero
                    } else if (c.contenido > 0 && c.contenido < 9) {

                        //Pone el color de los numeros cuando tiene una bomba cerca
                        if(c.contenido == 1) paintText.setColor(Color.BLUE);
                        else if(c.contenido == 2) paintText.setColor(Color.rgb(0,100,0));
                        else if(c.contenido == 3) paintText.setColor(Color.RED);
                        else paintText.setColor(Color.BLACK);

                        //Centra el numero dentro de la casilla
                        float textY = c.y + (c.ancho / 2f) - ((paintText.descent() + paintText.ascent()) / 2f);
                        canvas.drawText(String.valueOf(c.contenido), c.x + (c.ancho/2f), textY, paintText);
                    }
                }
            }
        }
    }


    //Recibe el evento o toque crudo y se lo pasa al gestureDetector para diferenciar de un toque largo a uno corto
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Pass event to GestureDetector
        return gestureDetector.onTouchEvent(event);
    }

    //Clase del escuchador de gestos.(Si es un clic corto o un clic largo)
    private class GestureListener extends GestureDetector.SimpleOnGestureListener {

        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }

        // Clic corto -> destapa casilla
        @Override
        public boolean onSingleTapUp(MotionEvent e) {
            if (!active) return false;

            int x = (int) e.getX();
            int y = (int) e.getY();

            for (int i = 0; i < side; i++) {
                for (int j = 0; j < side; j++) {
                    if (casillas[i][j].dentro(x, y)) {

                        if (casillas[i][j].esBandera) return true; // Protege las celdas marcadas con bandera

                        // Si el contenido de la celda es una bomba=80 para el cronometro y termina el juego revelando toddo el tablero
                        if (casillas[i][j].contenido == 80) {
                            casillas[i][j].destapado = true;
                            active = false;

                            // Notifica al MainActivity para parar el contador
                            if (listener != null) listener.onGameLost();

                            revelarTodo();
                            invalidate(); //Asegura que la celda que ya se toco no pueda volver a ser seleccionada
                        }
                        // Si el contenido de la celda es cero llama al metodo recursivo para despejar todas las cercanas con 0
                        else if (casillas[i][j].contenido == 0) {
                            destapar(i, j);
                            invalidate(); //Asegura que la celda que ya se toco no pueda volver a ser seleccionada
                            checkGameWin(); // Revisa si ya se han cumplido las condiciones para ganar el juego
                        }
                        // Si toca numero, solo destapa la celda seleccionada
                        else {
                            casillas[i][j].destapado = true;
                            invalidate(); //Asegura que la celda que ya se toco no pueda volver a ser seleccionada
                            checkGameWin(); // Revisa si ya se han cumplido las condiciones para ganar el juego
                        }
                    }
                }
            }
            return true;
        }

        //Clic largo para poner bandera
        @Override
        public void onLongPress(MotionEvent e) {
            if (!active) return;
            int x = (int) e.getX();
            int y = (int) e.getY();

            for (int i = 0; i < side; i++) {
                for (int j = 0; j < side; j++) {
                    if (casillas[i][j].dentro(x, y)) {
                        if (!casillas[i][j].destapado) {
                            casillas[i][j].esBandera = !casillas[i][j].esBandera;
                            invalidate();
                            checkGameWin();
                        }
                    }
                }
            }
        }
    }

    // Revela con metodo recursivo aquellas casillas alrededor que tengan de contenido = 0
    private void destapar(int fil, int col) {
        if (fil >= 0 && fil < side && col >= 0 && col < side) {
            if (casillas[fil][col].esBandera) return;

            if (casillas[fil][col].contenido == 0) {
                casillas[fil][col].destapado = true;
                casillas[fil][col].contenido = 50; // Marca la celda a "seleccionada"

                destapar(fil, col + 1);
                destapar(fil, col - 1);
                destapar(fil + 1, col);
                destapar(fil - 1, col);
                destapar(fil - 1, col - 1);
                destapar(fil - 1, col + 1);
                destapar(fil + 1, col + 1);
                destapar(fil + 1, col - 1);
            } else if (casillas[fil][col].contenido >= 1 && casillas[fil][col].contenido <= 8) {
                casillas[fil][col].destapado = true;
            }
        }
    }

    //Revela toddo el tablero usualmente lo uso para cuando el jugador pierde la partida
    private void revelarTodo() {
        for (int i = 0; i < side; i++) {
            for (int j = 0; j < side; j++) {
                casillas[i][j].destapado = true;
                casillas[i][j].esBandera = false;
            }
        }
    }
}