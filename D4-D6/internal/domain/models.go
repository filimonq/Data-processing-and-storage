package domain

import "time"

type City struct {
	CityName string
}

type Airport struct {
	AirportCode string
	AirportName string
	City        string
}

type InboundFlight struct {
	FlightNo    string
	Origin      string
	ArrivalTime string
	DaysOfWeek  []int64
}

type OutboundFlight struct {
	FlightNo      string
	Destination   string
	DepartureTime string
	DaysOfWeek    []int64
}

type FlightSearchResult struct {
	RouteNo     string
	Departure   time.Time
	Arrival     time.Time
	Connections int
	Price       float64
}
type BookingRequest struct {
	FlightID      int
	PassengerName string
	PassengerID   string
	BookingClass  string
}

type BoardingPass struct {
	TicketNo     string
	FlightID     int
	BoardingNo   int
	SeatNo       string
	BoardingTime time.Time
}

type BookingResult struct {
	BookRef string
}
