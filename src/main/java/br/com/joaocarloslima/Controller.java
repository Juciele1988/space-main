package br.com.joaocarloslima;

import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;

public class Controller implements Initializable {

    @FXML
    AnchorPane pane;
    @FXML
    Label level;
    @FXML
    Label pontos;

    private int frame = 0;
    private Jogo jogo = new Jogo();
    private boolean gameOver = false;

    public void keyHandler(KeyEvent event) {

        if (gameOver) return;

        switch (event.getCode()) {
            case LEFT:
                jogo.getNave().setDirecao(Direcao.ESQUERDA);
                jogo.getNave().mover();
                break;
            case RIGHT:
                jogo.getNave().setDirecao(Direcao.DIREITA);
                jogo.getNave().mover();
                break;
            case SPACE:
                atirar();
                break;
            default:
                break;
        }
    }

    private void atualizar() {

        if (gameOver) return;

        try {

            frame++;
            if (frame % 100 == 0) {
                var meteoro = jogo.criarMeteoro();
                pane.getChildren().add(meteoro.getImagem());
            }

            var assetsCopia = new ArrayList<>(jogo.getAssets());

            for (Asset asset : assetsCopia) {
                asset.mover();

                if (asset.getY() > 480 || asset.getY() < -50 || asset.getX() > 640 || asset.getX() < -50) {
                    pane.getChildren().remove(asset.getImagem());
                    jogo.getAssets().remove(asset);
                    continue;
                }

                if (asset instanceof Tiro) {
                    Tiro tiro = (Tiro) asset;

                    for (Asset meteoroAsset : assetsCopia) {
                        if (meteoroAsset instanceof Meteoro) {
                            Meteoro meteoro = (Meteoro) meteoroAsset;

                            if (!jogo.getAssets().contains(tiro) || !jogo.getAssets().contains(meteoro)) {
                                continue;
                            }

                            if (tiro.colidiuCom(meteoro)) {
                                meteoro.tomarTiro(tiro);

                                pane.getChildren().remove(tiro.getImagem());
                                jogo.getAssets().remove(tiro);

                                if (meteoro.getPoder() <= 0) {
                                    pane.getChildren().remove(meteoro.getImagem());
                                    jogo.getAssets().remove(meteoro);
                                    jogo.pontuar();
                                }
                            }
                        }
                    }
                }

                if (asset instanceof Meteoro) {
                    Meteoro meteoro = (Meteoro) asset;

                    if (jogo.getAssets().contains(jogo.getNave()) && meteoro.colidiuCom(jogo.getNave())) {

                        gameOver = true;

                        pane.getChildren().remove(jogo.getNave().getImagem());
                        pane.getChildren().remove(meteoro.getImagem());

                        jogo.getAssets().remove(jogo.getNave());
                        jogo.getAssets().remove(meteoro);

                        System.out.println("GAME OVER!");

                    }
                }

                ImageView img = asset.getImagem();
                if (img != null) {
                    img.setLayoutX(asset.getX());
                    img.setLayoutY(asset.getY());
                }
            }

            pontos.setText(jogo.getPontos() + "");
            level.setText(jogo.getNivel() + "");

        } catch (Exception e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void initialize(URL arg0, ResourceBundle arg1) {

        ImageView naveImagem = jogo.getNave().getImagem();
        
        pane.getChildren().add(naveImagem); 
        
        clockThread();
    }

    public void clockThread() {
        Thread thread = new Thread(() -> {
            while (!gameOver) { 
                try {
                    Thread.sleep(20); 
                    if (gameOver) break; 
                    Platform.runLater(() -> atualizar());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        thread.setDaemon(true); 
        thread.start();
    }

    private void atirar() {
        if (gameOver) return; 
        var tiro = jogo.atirar();
        pane.getChildren().add(tiro.getImagem());
    }
}