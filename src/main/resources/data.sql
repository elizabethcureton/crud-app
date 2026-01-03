INSERT INTO client (
    company_name,
    website_uri,
    phone_number,
    street_address,
    city,
    state,
    zip_code
) VALUES (
    'Aquent',
    'https://www.aquent.com',
    '617-535-5000',
    '501 Boylston St',
    'Boston',
    'MA',
    '02116'
), (
    'Haworth',
    'https://www.haworth.com',
    '616-393-3000',
    'One Haworth Center',
    'Holland',
    'MI',
    '49423'
), (
    'MillerKnoll',
    'https://www.millerknoll.com',
    '123-456-7890',
    '855 E Main Ave',
    'Zeeland',
    'MI',
    '49464'
);

INSERT INTO person (
    first_name,
    last_name,
    email_address,
    street_address,
    city,
    state,
    zip_code,
    client_id
) VALUES (
    'John',
    'Smith',
    'fake1@aquent.com',
    '123 Any St.',
    'Asheville',
    'NC',
    '28801',
    1
), (
    'Jane',
    'Smith',
    'fake2@aquent.com',
    '123 Any St.',
    'Asheville',
    'NC',
    '28801',
    1
),
(
    'Sarah',
    'Smith',
    'fake1@millerknoll.com',
    '123 Main St.',
    'Zeeland',
    'MI',
    '49464',
    3
),
(
    'Tom',
    'Jones',
    'fake1@haworth.com',
    '123 Main St.',
    'Holland',
    'MI',
    '49423',
    2
);

