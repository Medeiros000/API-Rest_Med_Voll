package med.voll.api.model;

import med.voll.api.dto.EnderecoDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnderecoTest {

    @Test
    void atualizarInformacoesChangesProvidedFieldsAndPreservesNullFields() {
        Endereco endereco = new Endereco(
                "Rua antiga", "Centro", "12345678", "10", "Casa", "São Paulo", "SP");
        EnderecoDto atualizacao = new EnderecoDto(
                "Rua nova", null, null, null, null, "20", null);

        endereco.atualizarInformacoes(atualizacao);

        assertEquals("Rua nova", endereco.getLogradouro());
        assertEquals("Centro", endereco.getBairro());
        assertEquals("12345678", endereco.getCep());
        assertEquals("20", endereco.getNumero());
        assertEquals("Casa", endereco.getComplemento());
        assertEquals("São Paulo", endereco.getCidade());
        assertEquals("SP", endereco.getUf());
    }

    @Test
    void atualizarInformacoesCanChangeEveryField() {
        Endereco endereco = new Endereco(
                "Rua antiga", "Centro", "12345678", "10", "Casa", "São Paulo", "SP");
        EnderecoDto atualizacao = new EnderecoDto(
                "Rua nova", "Jardins", "87654321", "Campinas", "MG", "200", "Apto 2");

        endereco.atualizarInformacoes(atualizacao);

        assertEquals("Rua nova", endereco.getLogradouro());
        assertEquals("Jardins", endereco.getBairro());
        assertEquals("87654321", endereco.getCep());
        assertEquals("200", endereco.getNumero());
        assertEquals("Apto 2", endereco.getComplemento());
        assertEquals("Campinas", endereco.getCidade());
        assertEquals("MG", endereco.getUf());
    }
}
