package db

import (
	"context"
	"database/sql"
	"fmt"
	"skyroute/internal/domain"
	"time"

	"github.com/lib/pq"
)

type Repository struct {
	db *sql.DB
}

func NewRepository(connStr string) (*Repository, error) {
	db, err := sql.Open("postgres", connStr)
	if err != nil {
		return nil, err
	}
	if err := db.Ping(); err != nil {
		return nil, err
	}
	return &Repository{db: db}, nil
}

func (r *Repository) GetCities(ctx context.Context) ([]domain.City, error) {
	rows, err := r.db.QueryContext(ctx, `
		SELECT DISTINCT city->>'en'
		FROM airports_data
		ORDER BY 1
	`)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var cities []domain.City
	for rows.Next() {
		var c domain.City
		if err := rows.Scan(&c.CityName); err != nil {
			return nil, err
		}
		cities = append(cities, c)
	}
	return cities, nil
}

func (r *Repository) GetAirports(ctx context.Context) ([]domain.Airport, error) {
	rows, err := r.db.QueryContext(ctx, `
		SELECT airport_code, airport_name->>'en', city->>'en'
		FROM airports_data
		ORDER BY airport_code
	`)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var airports []domain.Airport
	for rows.Next() {
		var a domain.Airport
		if err := rows.Scan(&a.AirportCode, &a.AirportName, &a.City); err != nil {
			return nil, err
		}
		airports = append(airports, a)
	}
	return airports, nil
}

func (r *Repository) GetAirportsByCity(ctx context.Context, cityName string) ([]domain.Airport, error) {
	rows, err := r.db.QueryContext(ctx, `
		SELECT airport_code, airport_name->>'en', city->>'en'
		FROM airports_data
		WHERE city->>'en' = $1
	`, cityName)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var airports []domain.Airport
	for rows.Next() {
		var a domain.Airport
		if err := rows.Scan(&a.AirportCode, &a.AirportName, &a.City); err != nil {
			return nil, err
		}
		airports = append(airports, a)
	}
	return airports, nil
}

func (r *Repository) GetInboundSchedule(ctx context.Context, airportCode string) ([]domain.InboundFlight, error) {
	rows, err := r.db.QueryContext(ctx, `
		SELECT
			r.route_no,
			r.departure_airport,
			to_char(r.scheduled_time + r.duration, 'HH24:MI'),
			array_agg(DISTINCT d::int ORDER BY d::int)
		FROM routes r,
		     unnest(r.days_of_week) AS d
		WHERE r.arrival_airport = $1
		GROUP BY r.route_no, r.departure_airport, r.scheduled_time, r.duration
		ORDER BY r.route_no
	`, airportCode)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var flights []domain.InboundFlight
	for rows.Next() {
		var f domain.InboundFlight
		if err := rows.Scan(&f.FlightNo, &f.Origin, &f.ArrivalTime, pq.Array(&f.DaysOfWeek)); err != nil {
			return nil, err
		}
		flights = append(flights, f)
	}
	return flights, nil
}

func (r *Repository) GetOutboundSchedule(ctx context.Context, airportCode string) ([]domain.OutboundFlight, error) {
	rows, err := r.db.QueryContext(ctx, `
		SELECT
			r.route_no,
			r.arrival_airport,
			to_char(r.scheduled_time, 'HH24:MI'),
			array_agg(DISTINCT d::int ORDER BY d::int)
		FROM routes r,
		     unnest(r.days_of_week) AS d
		WHERE r.departure_airport = $1
		GROUP BY r.route_no, r.arrival_airport, r.scheduled_time
		ORDER BY r.route_no
	`, airportCode)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var flights []domain.OutboundFlight
	for rows.Next() {
		var f domain.OutboundFlight
		if err := rows.Scan(&f.FlightNo, &f.Destination, &f.DepartureTime, pq.Array(&f.DaysOfWeek)); err != nil {
			return nil, err
		}
		flights = append(flights, f)
	}
	return flights, nil
}

func (r *Repository) resolvePoint(ctx context.Context, point string) ([]string, error) {
	if len(point) == 3 {
		return []string{point}, nil
	}
	rows, err := r.db.QueryContext(ctx, `
		SELECT airport_code FROM airports_data WHERE city->>'en' = $1
	`, point)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var codes []string
	for rows.Next() {
		var code string
		if err := rows.Scan(&code); err != nil {
			return nil, err
		}
		codes = append(codes, code)
	}
	if len(codes) == 0 {
		return nil, fmt.Errorf("point not found: %s", point)
	}
	return codes, nil
}

func (r *Repository) SearchFlights(ctx context.Context, from, to string, date time.Time, class string, maxCons int) ([]domain.FlightSearchResult, error) {
	fromCodes, err := r.resolvePoint(ctx, from)
	if err != nil {
		return nil, err
	}
	toCodes, err := r.resolvePoint(ctx, to)
	if err != nil {
		return nil, err
	}

	rows, err := r.db.QueryContext(ctx, `
    SELECT DISTINCT ON (f.flight_id)
        f.route_no,
        f.scheduled_departure,
        f.scheduled_arrival,
        0 AS connections,
        COALESCE(p.predicted_price, 0)
    FROM flights f
    JOIN routes r ON f.route_no = r.route_no
    LEFT JOIN pricing_rules p
        ON p.route_no         = f.route_no
        AND p.fare_conditions = $3
        AND p.departure_month = EXTRACT(MONTH FROM f.scheduled_departure)
        AND p.day_of_week     = EXTRACT(ISODOW FROM f.scheduled_departure)
    WHERE r.departure_airport = ANY($1)
      AND r.arrival_airport   = ANY($2)
      AND f.scheduled_departure >= $4
      AND f.scheduled_departure <  $4 + interval '1 day'
      AND f.status IN ('Scheduled', 'On Time')
    ORDER BY f.flight_id, f.scheduled_departure
`, pq.Array(fromCodes), pq.Array(toCodes), class, date)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	results := []domain.FlightSearchResult{}
	for rows.Next() {
		var res domain.FlightSearchResult
		if err := rows.Scan(&res.RouteNo, &res.Departure, &res.Arrival, &res.Connections, &res.Price); err != nil {
			return nil, err
		}
		results = append(results, res)
	}
	return results, nil
}

func (r *Repository) CreateBooking(ctx context.Context, req domain.BookingRequest) (domain.BookingResult, error) {
	tx, err := r.db.BeginTx(ctx, nil)
	if err != nil {
		return domain.BookingResult{}, err
	}
	defer tx.Rollback()

	var bookRef string
	if err := tx.QueryRowContext(ctx, `
		SELECT substr(upper(md5(random()::text)), 1, 6)
	`).Scan(&bookRef); err != nil {
		return domain.BookingResult{}, err
	}

	var price float64
	if err := tx.QueryRowContext(ctx, `
    SELECT COALESCE(p.predicted_price, 0)
    FROM flights f
    JOIN pricing_rules p
        ON p.route_no         = f.route_no
        AND p.fare_conditions = $2
        AND p.departure_month = EXTRACT(MONTH FROM f.scheduled_departure)
        AND p.day_of_week     = EXTRACT(ISODOW FROM f.scheduled_departure)
    WHERE f.flight_id = $1
    LIMIT 1
	`, req.FlightID, req.BookingClass).Scan(&price); err != nil {
		return domain.BookingResult{}, err
	}

	if _, err := tx.ExecContext(ctx, `
		INSERT INTO bookings(book_ref, book_date, total_amount)
		VALUES ($1, now(), $2)
	`, bookRef, price); err != nil {
		return domain.BookingResult{}, err
	}

	var ticketNo string
	if err := tx.QueryRowContext(ctx, `
		SELECT lpad(floor(random() * 9999999999999)::bigint::text, 13, '0')
	`).Scan(&ticketNo); err != nil {
		return domain.BookingResult{}, err
	}

	if _, err := tx.ExecContext(ctx, `
    INSERT INTO tickets(ticket_no, book_ref, passenger_id, passenger_name, outbound)
    VALUES ($1, $2, $3, $4, true)
	`, ticketNo, bookRef, req.PassengerID, req.PassengerName); err != nil {
		return domain.BookingResult{}, err
	}

	if _, err := tx.ExecContext(ctx, `
		INSERT INTO segments(ticket_no, flight_id, fare_conditions, price)
		VALUES ($1, $2, $3, $4)
	`, ticketNo, req.FlightID, req.BookingClass, price); err != nil {
		return domain.BookingResult{}, err
	}

	if err := tx.Commit(); err != nil {
		return domain.BookingResult{}, err
	}
	return domain.BookingResult{BookRef: bookRef}, nil
}

func (r *Repository) CheckIn(ctx context.Context, ticketNo string, flightID int, seatNo string) (domain.BoardingPass, error) {
	tx, err := r.db.BeginTx(ctx, nil)
	if err != nil {
		return domain.BoardingPass{}, err
	}
	defer tx.Rollback()

	var count int
	if err := tx.QueryRowContext(ctx, `
		SELECT COUNT(*) FROM segments
		WHERE ticket_no = $1 AND flight_id = $2
	`, ticketNo, flightID).Scan(&count); err != nil {
		return domain.BoardingPass{}, err
	}
	if count == 0 {
		return domain.BoardingPass{}, fmt.Errorf("ticket not found for this flight")
	}

	var boardingNo int
	if err := tx.QueryRowContext(ctx, `
		SELECT COALESCE(MAX(boarding_no), 0) + 1
		FROM boarding_passes WHERE flight_id = $1
	`, flightID).Scan(&boardingNo); err != nil {
		return domain.BoardingPass{}, err
	}

	var boardingTime time.Time
	if err := tx.QueryRowContext(ctx, `
		SELECT scheduled_departure - interval '40 minutes'
		FROM flights WHERE flight_id = $1
	`, flightID).Scan(&boardingTime); err != nil {
		return domain.BoardingPass{}, err
	}

	if _, err := tx.ExecContext(ctx, `
		INSERT INTO boarding_passes(ticket_no, flight_id, boarding_no, seat_no)
		VALUES ($1, $2, $3, $4)
	`, ticketNo, flightID, boardingNo, seatNo); err != nil {
		return domain.BoardingPass{}, err
	}

	if err := tx.Commit(); err != nil {
		return domain.BoardingPass{}, err
	}

	return domain.BoardingPass{
		TicketNo:     ticketNo,
		FlightID:     flightID,
		BoardingNo:   boardingNo,
		SeatNo:       seatNo,
		BoardingTime: boardingTime,
	}, nil
}
