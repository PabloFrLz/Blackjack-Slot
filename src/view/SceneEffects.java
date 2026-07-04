package src.view;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.Bloom;
import javafx.scene.effect.BoxBlur;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DisplacementMap;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.effect.Glow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.effect.MotionBlur;
import javafx.scene.effect.PerspectiveTransform;
import javafx.scene.effect.Reflection;
import javafx.scene.effect.SepiaTone;
import javafx.scene.effect.Shadow;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

public class SceneEffects {
    private static Text texto;
    private static Timeline timeline;

    public SceneEffects(){}
    
    public static Text getTexto() {
        texto = new Text();
        texto.setFont(new Font(20));
        texto.setStyle(
            "-fx-font-weight: normal;"+
            "-fx-effect: null;"+
            "-fx-stroke: white;"+
            "-fx-text-fill: white;"+
            "-fx-font-family: 'Lucida Console';"+
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 10, 0, 0, 5);"
        );
        texto.setVisible(false); //invisivel
        return texto;
    }
    

    //__________________________________________ ANIMAÇÕES _________________________________________________
    



    // RELACIONADO A BOTÕES
    public static void pressButton(Node objeto){ // afunda o button, reduzindo sua escala. ideal para botoes vistos de cima, como o botão NEW ROUND.
        ScaleTransition press = new ScaleTransition(Duration.millis(100), objeto);
        efeitoDropShadow(objeto, Color.YELLOW, 40.0, 0.5); //acende o LED do Button
        press.setToX(0.95);
        press.setToY(0.95);
        press.setAutoReverse(true);
        press.setCycleCount(2); // Vai e volta
        press.play();
        press.setOnFinished(event -> {
            objeto.setEffect(null); //apaga o LED do Button
        });
    }

    public static void apertaButton(Node objeto) { // outra animação de botão apertado só que esse desloca 3 pixels para baixo. Ideal para buttons vistos de lado.
        TranslateTransition press = new TranslateTransition(Duration.millis(100), objeto);
        press.setByY(3); // move 3 pixels para baixo
        press.setAutoReverse(true);
        press.setCycleCount(2); // Vai e volta
        press.play();
    }

    //  RELACIONADO A MENSAGENS PISCANDO EM FORMA DE ALERTA OU AVISO
    public static void enableFlashingMessage(double x, double y, String msg){
        texto.setText(msg);
        texto.setLayoutX(x);
        texto.setLayoutY(y);
        texto.setVisible(true);
        //animação
        timeline = new Timeline( 
            new KeyFrame(Duration.ZERO, new KeyValue(texto.opacityProperty(), 1.0)),
            new KeyFrame(new Duration(500), new KeyValue(texto.opacityProperty(), 0.5)),
            new KeyFrame(new Duration(1000), new KeyValue(texto.opacityProperty(), 1.0))
        );

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.setAutoReverse(true);
        timeline.play();
    }

    public static void disableFlashingMessage(){
        if (timeline != null) {
            timeline.stop(); // para a animação
            texto.setVisible(false);
        }
    }

    //___________________________________________ EFEITOS __________________________________________________

    public static Reflection efeitoReflection(Node objeto){ //espelhamento
        Reflection reflection = new Reflection();
        reflection.setFraction(1.0);  // Define a fração do comprimento da reflexão
        reflection.setTopOffset(5.0); // Define a distância entre o objeto e sua reflexão
        objeto.setEffect(reflection);
        return reflection;
    }

    public static Bloom efeitoBloom(Node objeto){
        Bloom bloom = new Bloom();
        bloom.setThreshold(0.1);
        objeto.setEffect(bloom);
        return bloom;
    }

    public static BoxBlur efeitoBoxBlur(Node objeto){
        BoxBlur boxBlur = new BoxBlur();
        boxBlur.setWidth(6);
        boxBlur.setHeight(6);
        boxBlur.setIterations(2);
        objeto.setEffect(boxBlur);
        return boxBlur;
    }

    public static DisplacementMap efeitoDisplacement(Node objeto){
        DisplacementMap displacementMap = new DisplacementMap();
        displacementMap.setScaleX(0.1);
        displacementMap.setScaleY(0.1);
        objeto.setEffect(displacementMap);
        return displacementMap;
    }

    public static GaussianBlur efeitoGaussianBlur(Node objeto){
        GaussianBlur gaussianBlur = new GaussianBlur();
        gaussianBlur.setRadius(10);
        objeto.setEffect(gaussianBlur);
        return gaussianBlur;
    }

    public static Glow efeitoGlow(Node objeto){
        Glow glow = new Glow();
        glow.setLevel(1.0);
        objeto.setEffect(glow);
        return glow;
    }

    public static InnerShadow efeitoInnerShadow(Node objeto){
        InnerShadow innerShadow = new InnerShadow();
        innerShadow.setOffsetX(5);
        innerShadow.setOffsetY(5);
        innerShadow.setColor(Color.GRAY);
        objeto.setEffect(innerShadow);
        return innerShadow;
    }

    public static Lighting efeitoLighting(String type, Node objeto){
        Lighting lighting = new Lighting();
        if(type.equals("Distant")){
            Light.Distant light = new Light.Distant();
            light.setAzimuth(45);
            light.setElevation(30);
            lighting.setLight(light);

        } else if(type.equals("Point")){
            Light.Point light = new Light.Point();
            light.setX(50);
            light.setY(50);
            light.setZ(50);
            lighting.setLight(light);

        } else if(type.equals("Spot")){
            Light.Spot light = new Light.Spot();
            light.setX(50);
            light.setY(50);
            light.setZ(50);
            light.setPointsAtX(100);
            light.setPointsAtY(100);
            light.setSpecularExponent(2);
            lighting.setLight(light);
        }  

        objeto.setEffect(lighting);
        return lighting;
    }

    public static MotionBlur efeitoMotionBlur(Node objeto){
        MotionBlur motionBlur = new MotionBlur();
        motionBlur.setAngle(45);
        motionBlur.setRadius(10);
        objeto.setEffect(motionBlur);
        return motionBlur;
    }

    public static PerspectiveTransform efeitoPerspectiveTransform(Node objeto){
        PerspectiveTransform perspectiveTransform = new PerspectiveTransform();
        perspectiveTransform.setUlx(0);
        perspectiveTransform.setUly(0);
        perspectiveTransform.setUrx(200);
        perspectiveTransform.setUry(20);
        perspectiveTransform.setLlx(0);
        perspectiveTransform.setLly(200);
        perspectiveTransform.setLrx(200);
        perspectiveTransform.setLry(180);
        objeto.setEffect(perspectiveTransform);
        return perspectiveTransform;

    }

    public static SepiaTone efeitoSepiaTone(Node objeto){
        SepiaTone sepiaTone = new SepiaTone();
        sepiaTone.setLevel(0.8);
        objeto.setEffect(sepiaTone);
        return sepiaTone;

    }

    public static Shadow efeitoShadow(Node objeto){
        Shadow shadow = new Shadow();
        shadow.setRadius(10);
        shadow.setColor(Color.GRAY);
        objeto.setEffect(shadow);
        return shadow;
    }

    public static ColorAdjust efeitoColorAdjust(Node objeto){
        ColorAdjust colorAdjust = new ColorAdjust();
        colorAdjust.setBrightness(0.2);  // Ajuste de brilho
        colorAdjust.setContrast(0.3);    // Ajuste de contraste
        colorAdjust.setHue(0.1);         // Ajuste de matiz
        colorAdjust.setSaturation(0.5);  // Ajuste de saturação
        objeto.setEffect(colorAdjust);
        return colorAdjust;
    }

    // não confundir esta classe "Effects" com a classe do javafx "Effect"
    public static void efeitoBlend(Effect efeito1, Effect efeito2){ //da pra combinar dois efeitos diferentes
        Blend blend = new Blend();
        blend.setMode(BlendMode.MULTIPLY);  // Define o modo de blend
        blend.setTopInput(efeito1);
        blend.setBottomInput(efeito2);
    }

    public static void efeitoDropShadow(Node objeto, Color cor, double distancia, double intensidade){
        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(distancia);
        dropShadow.setOffsetX(1.0);
        dropShadow.setOffsetY(1.0);
        dropShadow.setSpread(intensidade); // 1.0 == 100% da cor original — máximo de intensidade
        dropShadow.setColor(cor);
        objeto.setEffect(dropShadow);
    }
}

