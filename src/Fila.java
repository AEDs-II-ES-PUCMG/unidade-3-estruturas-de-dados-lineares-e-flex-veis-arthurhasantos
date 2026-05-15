import java.util.NoSuchElementException;
import java.util.Objects;

public class Fila<E> {

	private Celula<E> inicio;
	private Celula<E> fim;

	public Fila() {
		inicio = new Celula<E>();
		fim = inicio;
	}

	public boolean vazia() {
		return inicio == fim;
	}

	public void enfileirar(E elemento) {

		Celula<E> nova = new Celula<E>(elemento);
		fim.setProximo(nova);
		fim = nova;
	}

	public E desenfileirar() {

		E removido = consultarProximoDaFila();
		inicio.setProximo(inicio.getProximo().getProximo());
		if (inicio.getProximo() == null) {
			fim = inicio;
		}
		return removido;
	}

	public E consultarProximoDaFila() {

		if (vazia()) {
			throw new NoSuchElementException("Nao há nenhum elemento na fila!");
		}
		return inicio.getProximo().getItem();
	}

	/**
	 * Percorre a fila (do início ao fim da fila) e conta elementos iguais a {@code alvo}.
	 * Usa {@link Objects#equals(Object, Object)}.
	 *
	 * @param alvo elemento a comparar por igualdade
	 * @return quantidade de ocorrências encontradas na fila
	 */
	public int contarOcorrencias(E alvo) {

		int quantidade = 0;
		for (Celula<E> atual = inicio.getProximo(); atual != null; atual = atual.getProximo()) {
			if (Objects.equals(atual.getItem(), alvo)) {
				quantidade++;
			}
		}
		return quantidade;
	}

	/**
	 * Desenfileira até {@code numItens} elementos do início desta fila e os transfere para uma nova fila,
	 * preservando a ordem de chegada. Se esta fila tiver menos itens que {@code numItens}, esvazia a origem
	 * transferindo apenas o que existe.
	 *
	 * @param numItens quantidade pretendida para o lote
	 * @return nova {@link Fila} com os elementos removidos (pode ficar vazia se esta fila estiver vazia ou {@code numItens} for menor ou igual a zero)
	 */
	public Fila<E> extrairLote(int numItens) {

		Fila<E> lote = new Fila<>();
		if (numItens <= 0) {
			return lote;
		}

		for (int i = 0; i < numItens && !vazia(); i++) {
			lote.enfileirar(this.desenfileirar());
		}
		return lote;
	}
}
