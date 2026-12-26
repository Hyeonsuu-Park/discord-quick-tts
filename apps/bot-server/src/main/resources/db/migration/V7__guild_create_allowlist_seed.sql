-- 허용 목록을 처음 채웠는지 남긴다(ADR 0083). 줄이 있으면 채운 것이고, 줄은 하나뿐이다(id = 1).
-- 이 표가 없을 때는 목록이 비어 있으면 처음 켠 것으로 보아서, 마지막 서버를 빼고 다시 켜면 뺀 서버가 다시 들어갔다.
-- 늘리기만 하는 마이그레이션이다(ADR 0073). 앞 판 서버는 이 표를 모르고 그대로 돈다.
create table allowlist_seed (
    id        int         not null primary key,
    seeded_at datetime(6) not null
);

-- 이미 목록이 있는 DB 는 채운 것으로 본다. 비어 있으면 다음에 켤 때 한 번 채운다.
insert into allowlist_seed (id, seeded_at)
select 1, min(allowed_at) from allowed_guild having count(*) > 0;
