/**
 * Componente visual que representa os Paineis Split-Flap dispostos na GUI.
 *
 * @author Pablo F. L.
 * @version 1.0.0.12
 * @since 2025
 * Última modificação: 14/09/2025 - Ajuste para padrão de projetos MVVM
*/

package src.view;
import javafx.scene.control.Button;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

public class Aposta {
    public static final int AXIS_X_BANNER = 555;
    public static final int AXIS_Y_BANNER = 130;
    private ImageView background;
    private ImageView backgroundBannerEmpate;
    private ImageView backgroundBannerEstouro;
    private ImageView backgroundBannerInfo;
    private Button buttonOK;
    private Button buttonBACK;

    private Spinner<Integer> spinnerMakeBet;
    
    public Aposta(){
        // background escuro com opacidade de 20%
        background = new ImageView(new Image("file:recursos/background-info-screen.png"));
        background.setVisible(false); //só será visivel quando o usuario for fazer aposta.
        // banner informando ser empate
        backgroundBannerEmpate = new ImageView(new Image("file:recursos/banner-empate-screen.png"));
        backgroundBannerEmpate.setVisible(false); //só será visivel quando o usuario for fazer aposta.
        backgroundBannerEmpate.setLayoutX(AXIS_X_BANNER);
        backgroundBannerEmpate.setLayoutY(AXIS_Y_BANNER);
        // banner informando ser estouro
        backgroundBannerEstouro = new ImageView(new Image("file:recursos/banner-estouro-screen.png"));
        backgroundBannerEstouro.setVisible(false); //só será visivel quando o usuario for fazer aposta.
        backgroundBannerEstouro.setLayoutX(AXIS_X_BANNER);
        backgroundBannerEstouro.setLayoutY(AXIS_Y_BANNER);
        // banner com as informaçoes sobre o jogo e apostas
        backgroundBannerInfo = new ImageView(new Image("file:recursos/banner-info-screen.png"));
        backgroundBannerInfo.setVisible(false); //invisivel
        backgroundBannerInfo.setLayoutX(AXIS_X_BANNER);
        backgroundBannerInfo.setLayoutY(AXIS_Y_BANNER);
        
        buttonOK = new Button();
        buttonOK.setGraphic(new ImageView(new Image("file:recursos/button-OK.png")));
        buttonOK.setStyle("-fx-background-color: transparent;"); //CSS pra remover fundo branco do botão
        buttonOK.setVisible(false); //invisivel
        buttonOK.setDisable(true); //desabilita
        buttonOK.setLayoutX(AXIS_X_BANNER+680);
        buttonOK.setLayoutY(AXIS_Y_BANNER+555);

        buttonBACK = new Button();
        buttonBACK.setGraphic(new ImageView(new Image("file:recursos/button-voltar.png")));
        buttonBACK.setStyle("-fx-background-color: transparent;"); //CSS pra remover fundo branco do botão
        buttonBACK.setVisible(false); //invisivel
        buttonBACK.setDisable(true); //desabilita
        buttonBACK.setLayoutX(AXIS_X_BANNER+580);
        buttonBACK.setLayoutY(AXIS_Y_BANNER+555);

        //aposta minima de $10 e máxima de $499.999,00. Necessário pois 2 * 499.999 = 999.998
        spinnerMakeBet = new Spinner<>();
        spinnerMakeBet.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 499999, 10, 2));
        spinnerMakeBet.setEditable(false); // Não permite que o usuário insira valores manualmente
        spinnerMakeBet.setLayoutX(AXIS_X_BANNER+318);
        spinnerMakeBet.setLayoutY(AXIS_Y_BANNER+525);
        spinnerMakeBet.setStyle(
            "-fx-background-color: black;" +   // Fundo do Spinner
            "-fx-control-inner-background: black;" + // Fundo interno do campo de entrada
            "-fx-text-fill: white;" + // Cor do texto
            "-fx-font-size: 28px;" + // Tamanho da fonte
            "-fx-pref-width: 200px;" + // Largura
            "-fx-pref-height: 50px;" // Altura
        );
        spinnerMakeBet.setVisible(false); //invisivel
        spinnerMakeBet.setDisable(true); //desabilitado

    }

    /**
     * Mostra a tela de apostas - tela que contém informações básicas sobre o jogo e campo para realizar a aposta.
     * 
     * @param
    */
    public void showBetScreen(){ 
        background.setVisible(true);
        backgroundBannerInfo.setVisible(true);
        spinnerMakeBet.setVisible(true);
        spinnerMakeBet.setDisable(false);
        SceneEffects.enableFlashingMessage(
            AXIS_X_BANNER + 85, 
            AXIS_Y_BANNER + 558, 
            "Faça sua aposta ➔"
        );

        buttonOK.setVisible(true);
        buttonOK.setDisable(false); 

        buttonBACK.setLayoutX(AXIS_X_BANNER+580);
        buttonBACK.setLayoutY(AXIS_Y_BANNER+555);
        buttonBACK.setVisible(true); 
        buttonBACK.setDisable(false);
    }

    /**
     * Oculta a tela de apostas.
     * 
     * @param
    */
    public void hideBetScreen(){ 
        background.setVisible(false);
        backgroundBannerInfo.setVisible(false);
        spinnerMakeBet.setVisible(false);
        spinnerMakeBet.setDisable(true);
        SceneEffects.disableFlashingMessage();

        buttonOK.setVisible(false);
        buttonOK.setDisable(true); 
        buttonBACK.setVisible(false); 
        buttonBACK.setDisable(true); 
    }


    /**
     * Mostra um banner informando haver EMPATE ou ESTOURO. Para as ocasiões onde ocorre empate ou o número {@code n} sorteado para ambos os jogadores é  {@code n > 21} 
     * 
     * @param bool {@code true} = Tela de EMPATE   |   {@code false} = Tela de ESTOURO 
    */
    public void showEmpateEstouroScreen(Boolean bool){
        if(bool){
            backgroundBannerEmpate.setVisible(true); //empate
            SceneEffects.efeitoDropShadow(backgroundBannerEmpate, Color.BLACK, 100, 0.6);
        }else{
            backgroundBannerEstouro.setVisible(true); //estouro
            SceneEffects.efeitoDropShadow(backgroundBannerEstouro, Color.BLACK, 100, 0.6);
        }
        background.setVisible(true);

    }


    /**
     * Oculta o banner de EMPATE/ESTOURO.
     * 
     * @param 
    */
    public void hideEmpateEstouroScreen(){
        background.setVisible(false);
        backgroundBannerEmpate.setVisible(false);
        backgroundBannerEstouro.setVisible(false);
        buttonBACK.setVisible(false); 
        buttonBACK.setDisable(true); 
    }

    /**
     * Getter da imagem de fundo da tela de EMPATE/ESTOURO com certa opacidade.
     * 
     * @param 
    */
    public ImageView getBackground() {return background;}

    /**
     * Getter do {@link Spinner<Integer>} que contém o campo de valores da aposta e setas para definir valor via mouse.
     * 
     * @param 
    */
    public Spinner<Integer> getSpinnerMakeBet() {return spinnerMakeBet;}

    /**
     * Getter do banner com as instruções iniciais do jogo - banner que compõe a tela de apostas.
     * 
     * @param 
    */
    public ImageView getBackgroundBannerInfo() { return backgroundBannerInfo; }

    /**
     * Getter do banner informando haver EMPATE.
     * 
     * @param 
    */
    public ImageView getBackgroundBannerEmpate() { return backgroundBannerEmpate; }

    /**
     * Getter do banner informando haver ESTOURO.
     * 
     * @param 
    */
    public ImageView getBackgroundBannerEstouro() { return backgroundBannerEstouro; }

    /**
     * Getter do {@link Button} que confirma a aposta realizada.
     * 
     * @param 
    */
    public Button getButtonOK() {return buttonOK;}

    /**
     * Getter do {@link Button} que cancela a aposta realizada e oculta a tela de apostas.
     * 
     * @param 
    */
    public Button getButtonBACK() {return buttonBACK;}
    

    

    
}
