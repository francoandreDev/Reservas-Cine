package com.frnco.reservas.infrastructure.config;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration
public class DemoCinemaDataInitializer {

	public static final UUID DEMO_SCREENING_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

	private static final UUID PREMIUM_AUDITORIUM_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
	private static final UUID STANDARD_AUDITORIUM_ID = UUID.fromString("11111111-1111-1111-1111-111111111112");

	@Bean
	ApplicationRunner seedDemoCinema(JdbcClient jdbc) {
		return args -> {
			for (AuditoriumSeed auditorium : auditoriums()) {
				jdbc.sql("""
								insert into cinema_auditoriums (id, name)
								values (:id, :name)
								on conflict (id) do update set name = excluded.name
								""")
						.param("id", auditorium.id())
						.param("name", auditorium.name())
						.update();
				for (String seat : auditorium.seats()) {
					jdbc.sql("""
									insert into cinema_seats (auditorium_id, code)
									values (:auditorium_id, :code)
									on conflict (auditorium_id, code) do nothing
									""")
							.param("auditorium_id", auditorium.id())
							.param("code", seat)
							.update();
				}
			}
			OffsetDateTime firstShowtime = OffsetDateTime.now().plusHours(2).withSecond(0).withNano(0);
			for (ScreeningSeed screening : screenings(firstShowtime)) {
				jdbc.sql("""
								insert into cinema_screenings (id, movie_title, auditorium_id, starts_at, ends_at)
								values (:id, :movie_title, :auditorium_id, :starts_at, :ends_at)
								on conflict (id) do update
								set movie_title = excluded.movie_title,
								    auditorium_id = excluded.auditorium_id,
								    starts_at = excluded.starts_at,
								    ends_at = excluded.ends_at
								""")
						.param("id", screening.id())
						.param("movie_title", screening.movieTitle())
						.param("auditorium_id", screening.auditoriumId())
						.param("starts_at", screening.startsAt())
						.param("ends_at", screening.endsAt())
						.update();
			}
		};
	}

	private List<AuditoriumSeed> auditoriums() {
		return List.of(
				new AuditoriumSeed(PREMIUM_AUDITORIUM_ID, "Sala 3 Premium", List.of(
						"A1", "A2", "A3", "A4", "A5", "A6",
						"B1", "B2", "B3", "B4", "B5", "B6",
						"C1", "C2", "C3", "C4", "C5", "C6",
						"D1", "D2", "D3", "D4", "D5", "D6")),
				new AuditoriumSeed(STANDARD_AUDITORIUM_ID, "Sala 1 General", List.of(
						"A1", "A2", "A3", "A4", "A5",
						"B1", "B2", "B3", "B4", "B5",
						"C1", "C2", "C3", "C4", "C5")));
	}

	private List<ScreeningSeed> screenings(OffsetDateTime base) {
		return List.of(
				new ScreeningSeed(DEMO_SCREENING_ID, "Interestelar", PREMIUM_AUDITORIUM_ID, base, base.plusMinutes(169)),
				new ScreeningSeed(
						UUID.fromString("22222222-2222-2222-2222-222222222223"),
						"Interestelar",
						STANDARD_AUDITORIUM_ID,
						base.plusHours(3),
						base.plusHours(5).plusMinutes(49)),
				new ScreeningSeed(
						UUID.fromString("22222222-2222-2222-2222-222222222224"),
						"Duna: Parte Dos",
						PREMIUM_AUDITORIUM_ID,
						base.plusMinutes(45),
						base.plusHours(3).plusMinutes(31)),
				new ScreeningSeed(
						UUID.fromString("22222222-2222-2222-2222-222222222225"),
						"Duna: Parte Dos",
						STANDARD_AUDITORIUM_ID,
						base.plusHours(4),
						base.plusHours(6).plusMinutes(46)),
				new ScreeningSeed(
						UUID.fromString("22222222-2222-2222-2222-222222222226"),
						"Spider-Man: A través del Spider-Verso",
						STANDARD_AUDITORIUM_ID,
						base.plusHours(1),
						base.plusHours(3).plusMinutes(20)));
	}

	private record AuditoriumSeed(UUID id, String name, List<String> seats) {
	}

	private record ScreeningSeed(
			UUID id,
			String movieTitle,
			UUID auditoriumId,
			OffsetDateTime startsAt,
			OffsetDateTime endsAt) {
	}
}
