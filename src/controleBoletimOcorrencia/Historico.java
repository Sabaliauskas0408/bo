package controleBoletimOcorrencia;

import java.util.ArrayList;

public class Historico {
	
	private ArrayList<String> registros;
	
	public Historico() {
		
		registros = new ArrayList<>();
		
	}
	
	public void adicionarRegistro(String registro) {
		
		registros.add(registro);
	}
	
	public void mostrarRegistros() {
		System.out.println(gerarTexto());
	}

	public String gerarTexto() {
		if(registros.isEmpty()) {
			return "Nenhum registro no histórico";
		}
		String texto = "";
		for(int i = 0; i < registros.size(); i++) {
			texto += (i+1) + ". " + registros.get(i) + "\n";
		}
		return texto;
	}
}
