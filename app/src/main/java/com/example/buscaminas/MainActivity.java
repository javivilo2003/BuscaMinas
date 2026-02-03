package com.example.buscaminas;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private Tablero tablero; //Tablero de juego
    private TextView txtCronometro; //Cronometro
    Button btnAction; // Boton de reinicio o inicio de partida
    private ImageView imgResultado; //Muestra un drawable depende del fin del juego (victoria o derrota)
    private CountDownTimer cuentaAtras;
    private boolean juegoIniciado = false; //Empieza en false para que apenas al abrir el juego el cronometro no empieze de primeras
    private static final long START_TIME_IN_MILLIS = 180000; //3 min del cronometro

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tablero = findViewById(R.id.tableroView);
        btnAction = findViewById(R.id.btnReiniciar);
        txtCronometro = findViewById(R.id.txtCronometro);
        imgResultado = findViewById(R.id.imgResultado);


        stopGameAndReset();

        tablero.setOnGameEventListener(new Tablero.OnGameEventListener() {
            @Override
            public void onGameLost() {
                // Para el cornometro
                if (cuentaAtras != null) {
                    cuentaAtras.cancel();
                }

                // Carga el estado inicial del programa
                juegoIniciado = false;
                btnAction.setText("INICIAR JUEGO");

                //Muestra la imagen de derrota
                imgResultado.setImageResource(R.drawable.derrota);
                imgResultado.setVisibility(View.VISIBLE);

                // Muestra mensaje de derrota
                String tiempo = txtCronometro.getText().toString();
                Toast.makeText(MainActivity.this,
                        "BOOM! Derrotado. Tiempo: " + tiempo,
                        Toast.LENGTH_LONG).show();
            }

            @Override
            public void onGameWon() {
                //Para el cronometro
                if (cuentaAtras != null) cuentaAtras.cancel();

                // Carga el estado inicial del programa
                juegoIniciado = false;
                btnAction.setText("INICIAR JUEGO");

                //Muestra la imagen de victoria
                imgResultado.setImageResource(R.drawable.victoria);
                imgResultado.setVisibility(View.VISIBLE);

                // Muestra mensaje de victoria
                String tiempo = txtCronometro.getText().toString();
                Toast.makeText(MainActivity.this, "FELICIDADES!!! GANASTES Tiempo: " + tiempo, Toast.LENGTH_LONG).show();
            }
        });

        btnAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!juegoIniciado) {
                    // Si el juego paro -> empieza toddo de nuevo
                    startGame();
                } else {
                    // Si el juego esta corriendo -> para el juego y reinicia al estado antes de empezar el juego
                    stopGameAndReset();
                }
            }
        });
    }

    //Empieza el juego
    private void startGame() {
        juegoIniciado = true;
        btnAction.setText("REINICIAR"); // Mientras estamos en juego el boton dice "Reiniciar"

        imgResultado.setVisibility(View.GONE); //Desaparecemos la imagen de final de juego para reiniciar

        // Desbloqueamos y se hace el tablero de nuevo con diferentes posiciones
        tablero.setBloqueado(false);
        tablero.iniciarJuego();
        tablero.invalidate();

        //
        empiezaCronometro();
    }

    private void stopGameAndReset() {
        juegoIniciado = false;
        btnAction.setText("INICIAR JUEGO"); // Cuando para el juego el boton dice "Iniciar juego"

        imgResultado.setVisibility(View.GONE); //Desaparecemos la imagen de final de juego para reiniciar

        // Cancelamos el cronometro y reseteamos el texto del cronometro
        if (cuentaAtras != null) {
            cuentaAtras.cancel();
        }
        txtCronometro.setText("03:00");

        // Vacia el tablero pero bloquea los toques
        tablero.iniciarJuego(); // Resetea las minas y posiciones
        tablero.setBloqueado(true); // Bloquea el tablero para que el jugador no pueda inteactuar
        tablero.invalidate();
    }

    private void empiezaCronometro() {
        // SI el cronometro esta corriendo lo paramos y reseteamos
        if (cuentaAtras != null) {
            cuentaAtras.cancel();
        }

        // 3 min
        cuentaAtras = new CountDownTimer(START_TIME_IN_MILLIS, 1000) {
            //Cuenta regresiva
            @Override
            public void onTick(long millisUntilFinished) {
                // Convert milliseconds to MM:SS format
                int minutes = (int) (millisUntilFinished / 1000) / 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;

                String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
                txtCronometro.setText(timeFormatted);
            }

            //Cuando finalize y el cronometro termine en 00:00 el juego termina y ponemos derrota
            @Override
            public void onFinish() {
                txtCronometro.setText("00:00");

                tablero.finalizarPorTiempo();
                imgResultado.setImageResource(R.drawable.derrota);
                imgResultado.setVisibility(View.VISIBLE);
            }
        }.start();
    }

}