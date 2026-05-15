import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;

public class App {

	/** Nome do arquivo de dados. O arquivo deve estar localizado na raiz do projeto */
    static String nomeArquivoDados;

    static final String NOME_ARQUIVO_PEDIDOS = "pedidos.txt";

    /** Ajuste com seu primeiro e segundo nome antes de enviar (usado no teste da fila na inicialização). */
    private static final String PRIMEIRO_NOME = "Arthur";

    /** Ajuste com seu primeiro e segundo nome antes de enviar (usado no teste da fila na inicialização). */
    private static final String SEGUNDO_NOME = "Santos";
    
    /** Scanner para leitura de dados do teclado */
    static Scanner teclado;

    /** Vetor de produtos cadastrados */
    static Produto[] produtosCadastrados;

    /** Quantidade de produtos cadastrados atualmente no vetor */
    static int quantosProdutos = 0;

    /** Fila de pedidos finalizados aguardando processamento (FIFO: início = mais tempo na fila). */
    static Fila<Pedido> filaPedidos = new Fila<>();
        
    static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /** Gera um efeito de pausa na CLI. Espera por um enter para continuar */
    static void pausa() {
        System.out.println("Digite enter para continuar...");
        teclado.nextLine();
    }

    /** Cabeçalho principal da CLI do sistema */
    static void cabecalho() {
        System.out.println("AEDs II COMÉRCIO DE COISINHAS");
        System.out.println("=============================");
    }
   
    static <T extends Number> T lerOpcao(String mensagem, Class<T> classe) {
        
    	T valor;
        
    	System.out.println(mensagem);
    	try {
            valor = classe.getConstructor(String.class).newInstance(teclado.nextLine());
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException 
        		| InvocationTargetException | NoSuchMethodException | SecurityException e) {
            return null;
        }
        return valor;
    }
    
    /** Imprime o menu principal, lê a opção do usuário e a retorna (int).
     * @return Um inteiro com a opção do usuário.
     */
    static int menu() {
        cabecalho();
        System.out.println("1 - Listar todos os produtos");
        System.out.println("2 - Procurar por um produto, por código");
        System.out.println("3 - Procurar por um produto, por nome");
        System.out.println("4 - Iniciar novo pedido");
        System.out.println("5 - Fechar pedido");
        System.out.println("6 - Extrair lote de até K pedidos (FIFO — retira do início da fila)");
        System.out.println("0 - Sair");
        System.out.print("Digite sua opção: ");
        return Integer.parseInt(teclado.nextLine());
    }
    
    /**
     * Lê os dados de um arquivo-texto e retorna um vetor de produtos. Arquivo-texto no formato
     * N  (quantidade de produtos) <br/>
     * tipo;descrição;preçoDeCusto;margemDeLucro;[dataDeValidade] <br/>
     * Deve haver uma linha para cada um dos produtos. Retorna um vetor vazio em caso de problemas com o arquivo.
     * @param nomeArquivoDados Nome do arquivo de dados a ser aberto.
     * @return Um vetor com os produtos carregados, ou vazio em caso de problemas de leitura.
     */
    static Produto[] lerProdutos(String nomeArquivoDados) {
    	
    	Scanner arquivo = null;
    	int numProdutos;
    	String linha;
    	Produto produto;
    	Produto[] produtosCadastrados;
    	
    	try {
    		arquivo = new Scanner(new File(nomeArquivoDados), Charset.forName("UTF-8"));
    		
    		numProdutos = Integer.parseInt(arquivo.nextLine());
    		produtosCadastrados = new Produto[numProdutos];
    		
    		for (int i = 0; i < numProdutos; i++) {
    			linha = arquivo.nextLine();
    			produto = Produto.criarDoTexto(linha);
    			produtosCadastrados[i] = produto;
    		}
    		quantosProdutos = numProdutos;
    		
    	} catch (IOException excecaoArquivo) {
    		produtosCadastrados = null;
    	} finally {
    		if (arquivo != null) {
    			arquivo.close();
    		}
    	}
    	
    	return produtosCadastrados;
    }
    
    /** Localiza um produto no vetor de produtos cadastrados, a partir do código de produto informado pelo usuário, e o retorna. 
     *  Em caso de não encontrar o produto, retorna null 
     */
    static Produto localizarProduto() {
        
    	Produto produto = null;
    	Boolean localizado = false;
    	
    	cabecalho();
    	System.out.println("Localizando um produto...");
        int idProduto = lerOpcao("Digite o código identificador do produto desejado: ", Integer.class);
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
        	if (produtosCadastrados[i].hashCode() == idProduto) {
        		produto = produtosCadastrados[i];
        		localizado = true;
        	}
        }
        
        return produto;   
    }
    
    /** Localiza um produto no vetor de produtos cadastrados, a partir do nome de produto informado pelo usuário, e o retorna. 
     *  A busca não é sensível ao caso. Em caso de não encontrar o produto, retorna null
     *  @return O produto encontrado ou null, caso o produto não tenha sido localizado no vetor de produtos cadastrados.
     */
    static Produto localizarProdutoDescricao() {
        
    	Produto produto = null;
    	Boolean localizado = false;
    	String descricao;
    	
    	cabecalho();
    	System.out.println("Localizando um produto...");
    	System.out.println("Digite o nome ou a descrição do produto desejado:");
        descricao = teclado.nextLine();
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
        	if (produtosCadastrados[i].descricao.equals(descricao)) {
        		produto = produtosCadastrados[i];
        		localizado = true;
    		}
        }
        
        return produto;
    }
    
    private static void mostrarProduto(Produto produto) {
    	
        cabecalho();
        String mensagem = "Dados inválidos para o produto!";
        
        if (produto != null){
            mensagem = String.format("Dados do produto:\n%s", produto);
        }
        
        System.out.println(mensagem);
    }
    
    /** Lista todos os produtos cadastrados, numerados, um por linha */
    static void listarTodosOsProdutos() {
    	
        cabecalho();
        System.out.println("\nPRODUTOS CADASTRADOS:");
        for (int i = 0; i < quantosProdutos; i++) {
        	System.out.println(String.format("%02d - %s", (i + 1), produtosCadastrados[i].toString()));
        }
    }
    
    /** 
     * Inicia um novo pedido.
     * Permite ao usuário escolher e incluir produtos no pedido.
     * @return O novo pedido
     */
    public static Pedido iniciarPedido() {
    	
    	int formaPagamento = lerOpcao("Digite a forma de pagamento do pedido, sendo 1 para pagamento à vista e 2 para pagamento a prazo", Integer.class);
    	Pedido pedido = new Pedido(LocalDate.now(), formaPagamento);
    	Produto produto;
    	int numProdutos;
    	
    	listarTodosOsProdutos();
    	System.out.println("Incluindo produtos no pedido...");
    	numProdutos = lerOpcao("Quantos produtos serão incluídos no pedido?", Integer.class);
        for (int i = 0; i < numProdutos; i++) {
        	produto = localizarProdutoDescricao();
        	if (produto == null) {
        		System.out.println("Produto não encontrado");
        		i--;
        	} else {
        		pedido.incluirProduto(produto);
        	}
        }
    	
    	return pedido;
    }
    
    /**
     * Finaliza um pedido, colocando-o ao final da fila flexível aguardando processamento.
     * @param pedido pedido atual ou {@code null}
     * @return {@code null} quando finalizado; o mesmo objeto se não houver o que gravar ou o pedido ficou incompleto
     */
    public static Pedido finalizarPedido(Pedido pedido) {

    	if (pedido == null) {
    		System.out.println("Não há pedido em andamento para finalizar.");
    		return null;
    	}

    	if (pedido.getQuantosProdutos() == 0) {
    		System.out.println("O pedido não possui produtos. Inclua itens antes de finalizar.");
    		return pedido;
    	}

    	filaPedidos.enfileirar(pedido);
    	System.out.println("Pedido finalizado e incluído no fim da fila de espera/processamento:");
    	System.out.println(pedido);
    	return null;
    }

    /**
     * Tirada de lote usando {@link Fila#extrairLote(int)}: remove até {@code K} pedidos do início (FIFO).
     */
    public static void listarLotePedidosNaFila() {

    	cabecalho();
    	if (filaPedidos.vazia()) {
    		System.out.println("A fila de pedidos está vazia.");
    		return;
    	}

    	Integer k = lerOpcao("Informe K (quantos pedidos tirar da frente da fila neste lote): ", Integer.class);
    	if (k == null || k <= 0) {
    		System.out.println("Valor inválido para K.");
    		return;
    	}

    	Fila<Pedido> lote = filaPedidos.extrairLote(k);
    	int n = 0;
    	while (!lote.vazia()) {
    		System.out.println("--- Pedido retirado do lote " + (++n) + " ---");
    		System.out.println(lote.desenfileirar());
    		System.out.println();
    	}

    	System.out.println("Pedidos extraídos no lote: " + n + " (ordenados pela chegada original na fila).");
    }

    private static void executarTestePreliminarFilaNomes() {

    	System.out.println("--- Tarefa 1: teste da Fila flexível (primeiro e segundo nome) ---");
    	Fila<Character> fila = new Fila<>();
    	String combinado = PRIMEIRO_NOME.trim() + " " + SEGUNDO_NOME.trim();

    	for (int i = 0; i < combinado.length(); i++) {
    		fila.enfileirar(combinado.charAt(i));
    	}

    	System.out.println("Caracteres enfileirados: \"" + combinado + "\"");

    	Character alvoParaContagem = ' ';
    	System.out.println("Ocorrências de espaço: " + fila.contarOcorrencias(alvoParaContagem));

    	System.out.println("Ordem FIFO ao desenfileirar até esvaziar:");
    	while (!fila.vazia()) {
    		System.out.print(fila.desenfileirar());
    	}
    	System.out.println();
    	System.out.println("--- Fim do teste preliminar ---\n");
    }

    static void gravarPedidosArquivo(String caminhoArquivo) {

    	List<Pedido> ordenados = new ArrayList<>();
    	while (!filaPedidos.vazia()) {
    		ordenados.add(filaPedidos.desenfileirar());
    	}

    	try (PrintWriter gravador = new PrintWriter(new File(caminhoArquivo), Charset.forName("UTF-8"))) {
    		gravador.println(ordenados.size());
    		for (Pedido p : ordenados) {
    			gravador.println(
    					String.join("|",
    							String.valueOf(p.getIdPedido()),
    							p.getDataPedido().toString(),
    							String.valueOf(p.getFormaDePagamento()),
    							String.valueOf(p.getQuantosProdutos())));
    			for (int i = 0; i < p.getQuantosProdutos(); i++) {
    				gravador.println(p.getProdutos()[i].gerarDadosTexto());
    			}
    		}
    	} catch (IOException e) {
    		System.err.println("Não foi possível gravar os pedidos: " + e.getMessage());
    	}

    	for (Pedido pe : ordenados) {
    		filaPedidos.enfileirar(pe);
    	}
    }
    
	public static void main(String[] args) {
		
		teclado = new Scanner(System.in, Charset.forName("UTF-8"));
        
		nomeArquivoDados = "produtos.txt";
        produtosCadastrados = lerProdutos(nomeArquivoDados);

        executarTestePreliminarFilaNomes();

        Pedido pedido = null;
        
        int opcao = -1;
      
        do{
            opcao = menu();
            switch (opcao) {
                case 1 -> listarTodosOsProdutos();
                case 2 -> mostrarProduto(localizarProduto());
                case 3 -> mostrarProduto(localizarProdutoDescricao());
                case 4 -> pedido = iniciarPedido();
                case 5 -> pedido = finalizarPedido(pedido);
                case 6 -> listarLotePedidosNaFila();
            }
            pausa();
        } while (opcao != 0);

        gravarPedidosArquivo(NOME_ARQUIVO_PEDIDOS);

        teclado.close();
    }
}
