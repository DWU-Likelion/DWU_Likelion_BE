INSERT INTO executives (generation_id, name, track, position, is_track_leader, display_order)
SELECT generations.id, seed.name, seed.track, seed.position, seed.is_track_leader, seed.display_order
FROM (VALUES
    (14, '김하희', 'FE', 'PRESIDENT', TRUE, 1),
    (14, '장수경', 'PD', 'VICE_PRESIDENT', TRUE, 2),
    (14, '신희진', 'BE', 'MEMBER', TRUE, 3),
    (14, '노윤선', 'BE', 'MEMBER', FALSE, 4),
    (14, '박슬기', 'FE', 'MEMBER', FALSE, 5),
    (14, '임하연', 'FE', 'MEMBER', FALSE, 6),
    (14, '유효민', 'PD', 'MEMBER', FALSE, 7),
    (13, '장하연', 'BE', 'PRESIDENT', TRUE, 1),
    (13, '남지연', 'FE', 'VICE_PRESIDENT', TRUE, 2),
    (13, '조정인', 'PD', 'MEMBER', TRUE, 3),
    (13, '김가현', 'BE', 'MEMBER', FALSE, 4),
    (13, '김민주', 'BE', 'MEMBER', FALSE, 5),
    (13, '이가연', 'BE', 'MEMBER', FALSE, 6),
    (13, '김하희', 'FE', 'MEMBER', FALSE, 7),
    (13, '허민영', 'FE', 'MEMBER', FALSE, 8),
    (13, '전지영', 'PD', 'MEMBER', FALSE, 9),
    (12, '홍성주', 'BE', 'PRESIDENT', TRUE, 1),
    (12, '오승연', 'FE', 'VICE_PRESIDENT', TRUE, 2),
    (12, '방혜진', 'PD', 'MEMBER', TRUE, 3),
    (12, '노소은', 'BE', 'MEMBER', FALSE, 4),
    (12, '이채연', 'BE', 'MEMBER', FALSE, 5),
    (12, '장우림', 'BE', 'MEMBER', FALSE, 6),
    (12, '주현정', 'BE', 'MEMBER', FALSE, 7),
    (12, '박소정', 'FE', 'MEMBER', FALSE, 8),
    (12, '박주희', 'FE', 'MEMBER', FALSE, 9)
) AS seed(generation_number, name, track, position, is_track_leader, display_order)
JOIN generations ON generations.number = seed.generation_number;
