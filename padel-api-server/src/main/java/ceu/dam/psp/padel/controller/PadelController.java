package ceu.dam.psp.padel.controller;

import java.time.LocalDate;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ceu.dam.psp.padel.dto.request.JugadorRequestDto;
import ceu.dam.psp.padel.dto.request.PartidoRequestDto;
import ceu.dam.psp.padel.dto.response.JugadorResponseDto;
import ceu.dam.psp.padel.dto.response.PartidoResponseDto;
import ceu.dam.psp.padel.exceptions.PadelInvalidDataException;
import ceu.dam.psp.padel.exceptions.PadelNotFoundException;
import ceu.dam.psp.padel.model.Jugador;
import ceu.dam.psp.padel.model.Partido;
import ceu.dam.psp.padel.service.JugadorFiltro;
import ceu.dam.psp.padel.service.PadelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class PadelController {
	private final PadelService service;
	private final ModelMapper mapper;

	@GetMapping("/partidos")
	public List<PartidoResponseDto> consultarProximosPartidos() {

		List<Partido> partidos = service.consultarProximosPartidos();

		return partidos.stream().map(p -> mapper.map(p, PartidoResponseDto.class)).toList();

	}

	@GetMapping("/partidos/{codigo}")
	public PartidoResponseDto consultarPartido(@PathVariable String codigo) throws PadelNotFoundException {
		Partido partidoConsul = service.consultarPartido(codigo);

		return mapper.map(partidoConsul, PartidoResponseDto.class);
	}

	@GetMapping("/jugadores/{idJugador}")
	public JugadorResponseDto consultarJugador(@PathVariable Long idJugador) throws PadelNotFoundException {
		Jugador jugadorConsul = service.consultarJugador(idJugador);

		return mapper.map(jugadorConsul, JugadorResponseDto.class);
	}

	@PostMapping("/jugadores")
	public JugadorResponseDto crearJugador(@Valid @RequestBody JugadorRequestDto jugador)
			throws PadelInvalidDataException {
		String nivelUpper = jugador.getNivel().toUpperCase();
		if (!jugador.getNivel().equals("PRINCIPIANTE") && !jugador.getNivel().equals("INTERMEDIO")
				&& !jugador.getNivel().equals("AVANZADO")) {
			throw new PadelInvalidDataException("Los datos de nivel son invalidos");
		}

		Jugador jug = mapper.map(jugador, Jugador.class);
		jug.setNivel(nivelUpper);
		jug = service.crearJugador(jug);
		return mapper.map(jug, JugadorResponseDto.class);
	}

	@PostMapping("/jugadores/{idOrganizador}/partidos")
	public String crearPartido(@RequestBody @Valid PartidoRequestDto partido, @PathVariable Long idOrganizador)
			throws PadelNotFoundException {
		service.consultarJugador(idOrganizador);

		if (partido.getFecha() == null) {
			partido.setFecha(LocalDate.now());
		}

		Partido partidoCreado = service.crearPartido(partido.getFecha(), partido.getHora(), partido.getIndividuales(),
				idOrganizador);

		return partidoCreado.getCodigo();
	}

	@PostMapping("/partidos/{codPartido}/jugadores/{idJugador}")
	public List<JugadorResponseDto> addJugador(@PathVariable String codPartido, @PathVariable Long idJugador)
			throws PadelNotFoundException, PadelInvalidDataException {
		Partido partido = service.consultarPartido(codPartido);
		Jugador jugador = service.consultarJugador(idJugador);

		for (Jugador jug : partido.getJugadores()) {
			if (jug.equals(jugador)) {
				throw new PadelInvalidDataException("Este jugador ya está apuntado al partido");
			}
		}

		if (partido.getIndividuales() && partido.getJugadores().size() == 2)
			throw new PadelInvalidDataException("El partido ya está completo");
		if (!partido.getIndividuales() && partido.getJugadores().size() == 4)
			throw new PadelInvalidDataException("El partido ya está completo");

		partido.getJugadores().add(jugador);
		service.actualizarJugadoresPartido(codPartido, partido.getJugadores());

		return partido.getJugadores().stream().map(p -> mapper.map(jugador, JugadorResponseDto.class)).toList();
	}

	@GetMapping("/jugadores/buscar")
	public List<JugadorResponseDto> buscarJugadores(@RequestParam(required = false) String nivel,
			@RequestParam(required = false) Integer edadMin, @RequestParam(required = false) Integer edadMax) {
		JugadorFiltro filtro = new JugadorFiltro(nivel, edadMin, edadMax);
		List<Jugador> jugadores = service.buscarJugadores(filtro);

		return jugadores.stream().map(j -> mapper.map(j, JugadorResponseDto.class)).toList();

	}

}
