-- Demo slots for tomorrow and the day after, so the API has something to show.
insert into slot (area, starts_at, ends_at, capacity) values
    ('AMS', dateadd(hour, 24, current_timestamp), dateadd(hour, 25, current_timestamp), 2),
    ('AMS', dateadd(hour, 26, current_timestamp), dateadd(hour, 27, current_timestamp), 10),
    ('UTR', dateadd(hour, 48, current_timestamp), dateadd(hour, 49, current_timestamp), 5);
