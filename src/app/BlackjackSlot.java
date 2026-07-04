/**
 * Classe principal da aplicação.
 *
 * @author Pablo
 * @version 1.0.0.12
 * @since 2025
 * Última modificação: 14/09/2025 - Ajuste para padrão de projetos MVVM
 */

package src.app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import src.view.View;

public class BlackjackSlot extends Application {
    //objetos de configuração de cena
    private Scene scene;
    private Pane root;
    //resoluções suportadas
    public static final int RES_FULLHD_X = 1920;
    public static final int RES_FULLHD_Y = 1080;
    //dimensões de reel
    public static final int DIM_REEL_X = 208;
    public static final int DIM_REEL_Y = 188;
    public static final int POS_REEL_1 = 215;
    public static final int POS_REEL_2 = 444; 
    public static final int POS_REEL_3 = 673; 
    public static final double RESIZE_RATIO = 0.65;
    private Text baseBoard; //referente a propriedade do software

    @Override
    public void start(Stage primaryStage) {
        root = new Pane();
        View view = new View(root);

        /*
         * Copyright
         * 
         * 
         */
        baseBoard = new Text(
            (RES_FULLHD_X / 2.2),
            (RES_FULLHD_Y - 100),
            "          © 2025 GreatField Inc. Todos os direitos reservados. \nÉ vedada a comercialização de Blackjack Slot™ sem autorização prévia.");
        baseBoard.setFont(new Font(9));
        baseBoard.setFill(Color.WHITESMOKE);
        root.getChildren().add(baseBoard);

        /*
         * Configurações finais
         * 
         * 
         */
        root.setStyle("-fx-background-color: rgb(45, 45, 45);");
        scene = new Scene(root, RES_FULLHD_X, RES_FULLHD_Y);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);//posiciona a tela corretamente nos cantos do monitor.
        primaryStage.sizeToScene(); // Atualiza a cena sem recriá-la
        primaryStage.setTitle("Blackjack Slot");
        primaryStage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }
    
}
