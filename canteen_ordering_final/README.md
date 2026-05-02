# Campus Canteen Express

Spring Boot + JPA + SQLite food ordering system.

## Major changes added

- New colorful animated home page with food background photo.
- Completely redesigned Student/Staff ordering page.
- Student/Staff flow: login -> list all canteens -> open canteen -> category-wise food menu -> food details -> quick + add to cart -> checkout -> payment -> pickup code.
- Cart supports multiple food items and quantity updates.
- Canteen owner can add detailed food information:
  - food ID
  - name
  - price
  - category
  - veg/non-veg type
  - preparation time
  - calories
  - spice level
  - ingredients
  - description
  - food photo URL
- Food photo is displayed in student ordering menu.
- Owner can view total revenue, today revenue, order count, order list and date-range revenue.
- Admin can view grand revenue and date-range revenue.
- JPA model updated with extra food fields.
- Old build files, Git folder and database files removed from this clean ZIP.

## How to run

```bash
mvn spring-boot:run
```

Then open:

```text
http://localhost:8080
```

## Default admin login

```text
Username: nec
Password: 123
```

## Note about food photos

Use a direct image URL while adding food. Example:

```text
https://images.unsplash.com/photo-1630383249896-424e482df921?auto=format&fit=crop&w=600&q=80
```

## Fix notes
- API responses now return safe DTO/Map data instead of direct JPA entities to avoid JSON recursion / invalid chunked encoding.
- Owner menu add/update/availability endpoints return food maps.
- Admin canteen add now validates fields and can auto-generate Canteen ID when left empty.
- Student menu preparation time is normalized: `15` displays as `15 min`.
- Home top cart button removed.
- Admin login placeholders no longer expose the default username/password.
