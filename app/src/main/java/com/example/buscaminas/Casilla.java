package com.example.buscaminas;

public class Casilla {
    public int x, y, ancho; // Coordenadas y tamaño de celda
    public int contenido = 0; // 0=vacia, 1-8=numero de bombas alrededor, 80=bomba
    public boolean destapado = false; //
    public boolean esBandera;

    // Fija coordenadas para pintar una celda
    public void fijarxy(int x, int y, int ancho) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
    }

    // Revisa que al tocar esta dentro de la celda
    public boolean dentro(int xx, int yy) {
        if (xx >= this.x && xx <= this.x + ancho && yy >= this.y && yy <= this.y + ancho) {
            return true;
        } else {
            return false;
        }
    }
}