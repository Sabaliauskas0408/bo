package controleBoletimOcorrencia;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Janela para consultar o histórico de um boletim pelo número.
 */
public class TelaHistorico extends JDialog {

	private GerenciadorOcorrencias gerenciador;
	private JTextField campoNumero = new JTextField(10);
	private JTextArea areaHistorico = new JTextArea(15, 45);

	public TelaHistorico(GerenciadorOcorrencias gerenciador) {
		super((java.awt.Frame) null, "SIGO - Histórico do boletim", true);
		this.gerenciador = gerenciador;

		JButton botaoBuscar = new JButton("Buscar");
		JButton botaoFechar = new JButton("Fechar");
		botaoBuscar.addActionListener(e -> buscar());
		botaoFechar.addActionListener(e -> dispose());

		JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
		topo.add(new JLabel("Número do BO:"));
		topo.add(campoNumero);
		topo.add(botaoBuscar);

		areaHistorico.setEditable(false);
		areaHistorico.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
		areaHistorico.setText("Digite o número do boletim e clique em Buscar.");

		JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		rodape.add(botaoFechar);

		JPanel conteudo = new JPanel(new BorderLayout(5, 5));
		conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		conteudo.add(topo, BorderLayout.NORTH);
		conteudo.add(new JScrollPane(areaHistorico), BorderLayout.CENTER);
		conteudo.add(rodape, BorderLayout.SOUTH);

		setContentPane(conteudo);
		getRootPane().setDefaultButton(botaoBuscar);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		pack();
		setLocationRelativeTo(null);
	}

	/** Abre a tela e só retorna quando ela for fechada. */
	public static void abrir(GerenciadorOcorrencias gerenciador) {
		TelaHistorico tela = new TelaHistorico(gerenciador);
		tela.setAlwaysOnTop(true);
		tela.setVisible(true);
	}

	private void buscar() {
		int numero;
		try {
			numero = Integer.parseInt(campoNumero.getText().trim());
		} catch (NumberFormatException e) {
			areaHistorico.setText("Digite um número de BO válido.");
			return;
		}

		Ocorrencia ocorrencia = gerenciador.buscarPorNumero(numero);

		if (ocorrencia == null) {
			areaHistorico.setText("Boletim nº " + numero + " não encontrado.");
		} else {
			areaHistorico.setText(
					"Histórico do BO nº " + numero
					+ " (" + ocorrencia.getCategoria() + " - " + ocorrencia.getStatus() + ")\n"
					+ "------------------------------------------------\n"
					+ ocorrencia.getHistoricoTexto());
		}
		areaHistorico.setCaretPosition(0);
	}
}
