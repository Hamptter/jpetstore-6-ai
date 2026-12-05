--
--    Copyright 2010-2026 the original author or authors.
--
--    Licensed under the Apache License, Version 2.0 (the "License");
--    you may not use this file except in compliance with the License.
--    You may obtain a copy of the License at
--
--       https://www.apache.org/licenses/LICENSE-2.0
--
--    Unless required by applicable law or agreed to in writing, software
--    distributed under the License is distributed on an "AS IS" BASIS,
--    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
--    See the License for the specific language governing permissions and
--    limitations under the License.
--

create table supplier (
    suppid int not null,
    name varchar(80) null,
    status varchar(2) not null,
    addr1 varchar(80) null,
    addr2 varchar(80) null,
    city varchar(80) null,
    state varchar(80) null,
    zip varchar(5) null,
    phone varchar(80) null,
    constraint pk_supplier primary key (suppid)
);

create table signon (
    username varchar(25) not null,
    password varchar(25)  not null,
    constraint pk_signon primary key (username)
);

create table account (
    userid varchar(80) not null,
    email varchar(80) not null,
    firstname varchar(80) not null,
    lastname varchar(80) not null,
    status varchar(2)  null,
    addr1 varchar(80) not null,
    addr2 varchar(40) null,
    city varchar(80) not  null,
    state varchar(80) not null,
    zip varchar(20) not null,
    country varchar(20) not null,
    phone varchar(80) not null,
    constraint pk_account primary key (userid)
);

create table profile (
    userid varchar(80) not null,
    langpref varchar(80) not null,
    favcategory varchar(30),
    mylistopt int,
    banneropt int,
    constraint pk_profile primary key (userid)
);

create table bannerdata (
    favcategory varchar(80) not null,
    bannername varchar(255)  null,
    constraint pk_bannerdata primary key (favcategory)
);

create table orders (
      orderid int not null,
      userid varchar(80) not null,
      orderdate date not null,
      shipaddr1 varchar(80) not null,
      shipaddr2 varchar(80) null,
      shipcity varchar(80) not null,
      shipstate varchar(80) not null,
      shipzip varchar(20) not null,
      shipcountry varchar(20) not null,
      billaddr1 varchar(80) not null,
      billaddr2 varchar(80)  null,
      billcity varchar(80) not null,
      billstate varchar(80) not null,
      billzip varchar(20) not null,
      billcountry varchar(20) not null,
      courier varchar(80) not null,
      totalprice decimal(10,2) not null,
      billtofirstname varchar(80) not null,
      billtolastname varchar(80) not null,
      shiptofirstname varchar(80) not null,
      shiptolastname varchar(80) not null,
      creditcard varchar(80) not null,
      exprdate varchar(7) not null,
      cardtype varchar(80) not null,
      locale varchar(80) not null,
      constraint pk_orders primary key (orderid)
);

create table orderstatus (
      orderid int not null,
      linenum int not null,
      timestamp date not null,
      status varchar(2) not null,
      constraint pk_orderstatus primary key (orderid, linenum)
);

create table lineitem (
      orderid int not null,
      linenum int not null,
      itemid varchar(10) not null,
      quantity int not null,
      unitprice decimal(10,2) not null,
      constraint pk_lineitem primary key (orderid, linenum)
);

create table category (
	catid varchar(10) not null,
	name varchar(80) null,
	descn varchar(255) null,
	constraint pk_category primary key (catid)
);

create table product (
    productid varchar(10) not null,
    category varchar(10) not null,
    name varchar(80) null,
    descn varchar(255) null,
    constraint pk_product primary key (productid),
        constraint fk_product_1 foreign key (category)
        references category (catid)
);

create index productCat on product (category);
create index productName on product (name);

create table item (
    itemid varchar(10) not null,
    productid varchar(10) not null,
    listprice decimal(10,2) null,
    unitcost decimal(10,2) null,
    supplier int null,
    status varchar(2) null,
    attr1 varchar(80) null,
    attr2 varchar(80) null,
    attr3 varchar(80) null,
    attr4 varchar(80) null,
    attr5 varchar(80) null,
    constraint pk_item primary key (itemid),
        constraint fk_item_1 foreign key (productid)
        references product (productid),
        constraint fk_item_2 foreign key (supplier)
        references supplier (suppid)
);

create index itemProd on item (productid);

create table inventory (
    itemid varchar(10) not null,
    qty int not null,
    constraint pk_inventory primary key (itemid)
);

CREATE TABLE sequence
(
    name               varchar(30)  not null,
    nextid             int          not null,
    constraint pk_sequence primary key (name)
);

-- AI-search catalog extensions. Original non-catalog tables are unchanged.
ALTER TABLE PRODUCT ADD COLUMN SIZE_TYPE VARCHAR(20);
ALTER TABLE PRODUCT ADD COLUMN ACTIVITY_LEVEL VARCHAR(20);
ALTER TABLE PRODUCT ADD COLUMN CARE_LEVEL VARCHAR(20);
ALTER TABLE PRODUCT ADD COLUMN DETAIL_DESCRIPTION CLOB;
ALTER TABLE PRODUCT ADD COLUMN IMAGE_PATH VARCHAR(255);
ALTER TABLE ITEM ADD COLUMN PATTERN VARCHAR(30);
ALTER TABLE ITEM ADD COLUMN ESTIMATED_AGE_STAGE VARCHAR(20);
ALTER TABLE ITEM ADD COLUMN DETAIL_DESCRIPTION CLOB;
ALTER TABLE ITEM ADD COLUMN IMAGE_PATH VARCHAR(255);
ALTER TABLE PRODUCT ADD CONSTRAINT CK_PRODUCT_SIZE CHECK (SIZE_TYPE IN ('SMALL','MEDIUM','LARGE','VARIABLE','UNKNOWN'));
ALTER TABLE PRODUCT ADD CONSTRAINT CK_PRODUCT_ACTIVITY CHECK (ACTIVITY_LEVEL IN ('LOW','MEDIUM','HIGH','UNKNOWN'));
ALTER TABLE PRODUCT ADD CONSTRAINT CK_PRODUCT_CARE CHECK (CARE_LEVEL IN ('EASY','MODERATE','HARD','UNKNOWN'));
ALTER TABLE ITEM ADD CONSTRAINT CK_ITEM_PATTERN CHECK (PATTERN IN ('SOLID','BICOLOR','TRICOLOR','STRIPED','SPOTTED','PATCHED','MOTTLED','OTHER','UNKNOWN'));
ALTER TABLE ITEM ADD CONSTRAINT CK_ITEM_AGE CHECK (ESTIMATED_AGE_STAGE IN ('ADULT','JUVENILE','UNKNOWN'));
CREATE TABLE ITEM_COLOR (
 ITEMID VARCHAR(10) NOT NULL,
 COLOR VARCHAR(30) NOT NULL,
 CONSTRAINT PK_ITEM_COLOR PRIMARY KEY (ITEMID,COLOR),
 CONSTRAINT FK_ITEM_COLOR_ITEM FOREIGN KEY (ITEMID) REFERENCES ITEM(ITEMID),
 CONSTRAINT CK_ITEM_COLOR CHECK (COLOR IN ('WHITE','BLACK','GRAY','BROWN','CREAM','GOLD','ORANGE','RED','YELLOW','GREEN','BLUE','PURPLE','PINK','BEIGE','SILVER','TAN','OTHER','UNKNOWN'))
);
CREATE INDEX IDX_ITEM_COLOR_COLOR ON ITEM_COLOR(COLOR);
CREATE INDEX IDX_ITEM_PATTERN ON ITEM(PATTERN);
CREATE INDEX IDX_ITEM_AGE ON ITEM(ESTIMATED_AGE_STAGE);

-- AI-Image-search catalog extensions. Original non-catalog tables are unchanged.
ALTER TABLE ITEM ADD COLUMN ITEM_IMAGE_EMBEDDING CLOB;