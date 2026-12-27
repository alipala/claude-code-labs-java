# Business rules

What the shop agreed on. The code should follow these six rules.

1. **Discount.** An order of 100.00 or more gets a discount of 10 percent. An order of 99.99 gets none.
2. **Rounding.** The total of an order is rounded once, at the end, to two decimals. Half a cent goes up: 101.115 becomes 101.12.
3. **Daily sales.** The report adds up quantity times unit price of every order of that day, before discount. Cancelled orders do not count.
4. **Cancelling.** Only an order with the status NEW can be cancelled. For any other status the API answers 409 Conflict, and the order does not change.
5. **The day of an order** is the day on which it was placed. It never changes.
6. **Stock.** An order is placed only when the stock service reports enough pieces for each line. Otherwise the API answers 409 Conflict and stores nothing. If the stock service does not answer, the API answers 503 Service Unavailable.
