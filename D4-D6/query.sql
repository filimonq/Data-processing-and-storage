CREATE TABLE pricing_rules AS
SELECT 
    f.route_no,
    s.fare_conditions,
    r.duration,
    EXTRACT(MONTH FROM f.scheduled_departure) AS departure_month,
    EXTRACT(ISODOW FROM f.scheduled_departure) AS day_of_week,
    CASE 
        WHEN EXTRACT(DAY FROM (f.scheduled_departure - b.book_date)) > 21 THEN 'Early'
        WHEN EXTRACT(DAY FROM (f.scheduled_departure - b.book_date)) BETWEEN 7 AND 21 THEN 'Standard'
        ELSE 'Late'
    END AS booking_category,
    ROUND(AVG(s.price)::numeric, 2) AS predicted_price,
    COUNT(*) AS sales_count
FROM segments s
JOIN flights f ON s.flight_id = f.flight_id
JOIN routes r ON f.route_no = r.route_no
JOIN tickets t ON s.ticket_no = t.ticket_no
JOIN bookings b ON t.book_ref = b.book_ref
GROUP BY 1, 2, 3, 4, 5, 6;
