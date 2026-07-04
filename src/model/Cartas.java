/**
 * Modelo usado para implementar a lógica de negócio das cartas na aplicação.
 * Os dados gerados aqui serão processados e apresentados ao usuário pelos componentes visuais. 
 *
 * @author Pablo F. L.
 * @version 1.0.0.12
 * @since 2025
 * Última modificação: 14/09/2025 - Ajuste para padrão de projetos MVVM
*/

package src.model;
import java.util.Random;

// [AVISO 1]: o numero 0 refere-se a imagem "symbol1.png", o número 1 a imagem "symbol2.png", e assim por diante.

public class Cartas {
    private static final int NUMBER_CARDS = 3;
    private int cartas[];
    private Random random;

    public Cartas(){
        this.cartas = new int[NUMBER_CARDS];
        this.random = new Random();
    }
    
    /**
     * Obtém o número sorteado de uma carta.
     *
     * @param id identificador do rolo (Reel.java) usado para obter o numero da carta sorteada em um determinado rolo.
    */
    public int getCarta(int id){ return cartas[id]; } // id do rolo (Reel.java) pega o simbolo sorteado associado a esse rolo.
    
    /**
     * Sorteia randomicamente 3 numeros (cartas). 
     *
     * @param 
    */
    public int[] gerarCartas(){ 
        for(int i=0; i < NUMBER_CARDS; i++){
            cartas[i] = random.nextInt(13);  
        }
        System.out.println("[SISTEMA]: Cartas geradas: ["+(cartas[0] + 1)+"] ["+(cartas[1] + 1)+"] ["+(cartas[2] + 1)+"].");

        // [AVISO 2]: ao printar, esta somando +1 no resultado pra alinhar com o valor das cartas na GUI.
        // então para "symbol1.png" temos 1. Para "symbol2.png" temos 2. E assim por diante até 13.
        // mas pra acessar as cartas no código ainda é o padrão informado no [AVISO 1].
        return cartas; 
    }

    /**
     * Retorna o resultado calculado da soma das 3 cartas. 
     *
     * @param 
    */
    public int resultadoSoma(){
        /*  
            __________________________________________________________________________
            [REGRAS BLACKJACK:                                                       ]
            [    • Às = 1 ou 11 (o que mais convier ao jogador);                     ]
            [    • 10,J,Q,K = 10;                                                    ]
            [    • 2,3,4,5,6,7,8,9 = possuem os valores informados, sem alteração.   ]
            ¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯¯
        */  

        int res = 0;
        for(int i=0; i < NUMBER_CARDS; i++){
            if(cartas[i] == 0){ // verifica se é Às. 
                res += 11; // valor maximo do Às é atribuido de imediato.
            }else{
                // Ao somar, esta somando +1 no resultado pra alinhar com o valor das cartas e resultar em uma soma correta.
                // por exemplo, quando (cartas[i] == 1), resultará na carta 2 na interface, então eu devo somar +1 pra pegar o numero correto 2. o mesmo ocorre com todos os demais valores.
                int valorCarta = cartas[i] + 1;
                if (valorCarta > 10) { valorCarta = 10; } // J, Q, K valem 10
                res += valorCarta;
            }
        }

        if(res >= 22){ //verifica se estourou
            for(int i=0; i < NUMBER_CARDS; i++){
                if(cartas[i] == 0){ // verifica se é Às. 
                    res -= 11; // subtrai o 11 somado no bloco anterior. 
                    res += 1;  // soma +1 - o segundo valor que Às pode assumir.
                }
                if(res <= 21){ //se já der um resultado menor que 22, retorna de imediato sem verificar se tem mais Ases.
                    System.out.println("[SISTEMA]: O resultado da jogada foi "+ res +".");
                    return res;
                }
            }
        }

        System.out.println("[SISTEMA]: O resultado da jogada foi "+ res +".");
        return res; //retorna o resultado pra ser printado na tela.
    }
}
