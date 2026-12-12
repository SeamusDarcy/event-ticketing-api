## Design Decisions

## #Stage 1: Spring Fundamentals

## @Service vs @Bean
- both are used to create a bean from a class
- @Service goes on at the class level and is good for when you write your own classes
- @Bean goes in its own config file at the method level and is good for when you are working with a class you can't edit
- @Bean is also good for objects that need setup

## @Value vs @ConfigurationProperties
- both read settings from the application.yml file into the code
- @Value reads one at a time, using a "${}" string each time it's used
- @ConfigurationProperties reads a group of related settings that share a prefix in the yml into one record
- @Value can be used for quick standalone settings
- @ConfigurationProperties is used for multiple settings together

## What happens between running main() and Tomcat accepting requests
- main() calls SpringApplication.run, which creates the container (the place to store beans), scans for beans and applies auto-configuration
- Spring then creates and wires every bean and runs their @PostConstruct methods
- Then Tomcat starts accepting requests

## What is a bean
- an object created and managed by Spring instead of writing new in code
- beans are stored in a container and handed to any class that asks for one
- a class becomes a bean through an annotation like @Service or @RestController, or through a @Bean method in a @Configuration class

## What auto-configuration does
- Spring Boot checks which libraries the project has and sets up a working default for each one
- e.g. the web starter brings in Tomcat, so Boot starts a web server
- it only does this when the right conditions are met, like the library being present
- if you create your own bean, it will be used instead of Spring's default one
- "debug: true" in the yml prints a report of what it turned on and what it skipped

### Constructor injection vs field injection
- constructor injection passes dependencies in as constructor parameters
- fields can be final, so dependencies never change or get left null after creation
- the class can't be created without its dependencies
- field injection hides dependencies and needs Spring or reflection to fill them in

### Stage 2: Basic REST API for Events

## API Basics
- RequestMapping at class level used as a shortcut for all Mapping methods in class as they build on from the initial RequestMapping
- Every Mapping method in Controller returns Http status 200 by default
- @RequestBody tells Spring to read the JSON in request body and convert it into the parameters type e.g. request record
- @Valid placed before @RequestBody parameter, it makes Spring check the records constraint (@NotNull) annotation before method runs, failure produces a 400 error and method never called
- Create in EventController returns a ResponseEntity<EventResponse> which is the staus code (201), the headers (location) and the body (eventResponse). to create the ResponseEntity we create a URI with the location path of new created event
- URI : builds the address that stores the newly created object to give back to client 


## Instant vs LocalDateTime
- for the Event object the time will be an Instant instead of a LocalDateTime
- LocalDateTime has no timezone attached, so one 7:30pm could be different from another 7:30pm
- Instant is a unique moment on the UTC timeline, so it can be converted to any timezone needed

### Event id
- in the Event object the id is final and has no setter
- the repository gives a new event its id when it builds the saved copy

## In Memory Storage 
- ConcurrentHashMap used for Id to event and AtomicLong for ID in repository both to avoid race condition 
- findById in repository return Optional<Event> so no unexpected null returns 
- findAll returns copy of maps values sorted via steam
- deleteById uses the result of remove instead of checking first so its one atomic step 

## @RequestParam vs @PathVariable
- both used inside the method parameters 
- PathVariable is used when the parameter is part of the path, the resource you mean 
- RequestParam is for anything after the ? in url for extra stuff like filters 

## ApiExceptionHandler
- ApiExceptionHandler in common package is used by spring as a global catch for all controllers
- it's marked with @RestControllerAdvice
- When EventService throws EventNotFoundException, it travels up through controller since nothing catchs it there
- Spring see's it and find method with @ExceptionHander(EventNotFoundException.class)
- for the EventNotFoundException we create our own custom exception since it happens at the service layer it shouldnt know about any HTTP status codes so we put it in custom terms and later turn its into a 404 with apiExceptionHandler

## ProblemDetail
- java object that represents an error response 
- when you return it from an @ExceptionHandler, Spring turns it into the JSON body and sets the HTTP status for it 
- its fields are Status (HTTP code), title (name for prob type), detail (readable explanation), instance (the request path that caused it), type (a URI identifying the kind of problem), extra Properties (any additional named fields you add with setProperty)
- setProperty takes two fields, name of the JSON field and the value to put there

## Http Errors 
- setProperty() can be used to assign an additional named field to a problemDetail (error response) to the JSON body
- BindingResult is the object that holds the outcome of validating the request, it contains one fieldError for each failed field
- FieldError is one field, and it shows this field failed and why 
- used a record for storing FieldValidationErrors with String for field and message as record is safer than a map here
- for 400 Bad Request response used custom small String for response since Spring default is long and technical 
- Jackson converts the JSON in request to our java objects 

## HttpMessageNotReadableException 
- during testing message not readable exception was returning before custom methodArgumentsNotValidException 
- added a new case to handle messageNotReadable to avoid unreadable errors
- added a log.warn to notReadable to have a log of what went wrong 

### Stage 3: PostgreSQL Persistence with Flyway and JPA

## Docker
- Lets you run the Postgres in a container so anyone else can run it using this container without needing system dependence 
- docker compose up : read compose.yaml and start everything
- docker compose ps : lists running containers 

## Image vs Container 
- Image : the blueprint "postgres:18" means the official Postgres image, Its a read only package you download once
- Container : a running instance of a copy made from the image

## Volumes 
- Used to keep data after container deleted. 
- Volume : separate storage area that Docker manages outside container 
- "pgdata:/var/lib/postgresql" in the compose.yaml means mount the volume called pgdata at that folder inside the container 

## Hibernate 
- lets java code talk to database without writing SQL by hand
- when you run save(object) Hibernate turns into into INSERT and turns SELECT results back into java object 
- In the venues class we make ID Long object type since it can be null, but latitude is double primitive type since it can never be null
- @Entity : put on any class that maps to a db table 
- @Table : on each class that is a table and then put (name = "name of table in db")
- @ID is how Hibernate knows this is a primary key 
- @Column(nullable = false) : means this is a column in db and it cant be null
- @ManyToOne : tells Hibernate that many Event rows can point to a single venue when put on Event column 
- fetch = FetchType.LAZY : controls when the object is loaded, when put on venue column of events Lazy means that loading an event does not load its venue. Hibernate puts a stand in there and only runs venue query when the code actually uses it
- optional = false : goes in @manyToOne brackets, in Event it means that each event must have a venue 
- @JoinColumn(name = "venue_id") : names the column in events table that stores the link. Hibernate uses it to turn Venue object into a number when saving and back into a venue when loading 

## Flyway 
- tool that builds and changes the DB's tables. 
- Write numbered SQL files "V1__create_venues.sql", "V2__create_venues.sql" 
- Flyway runs each one once in order and remembers which it has run 
- Each version is only ever ran once and on each new start it checks all existing file version and if they have been done it assumes the database was build off this 
- for this reason it is very important to never edit files once they have been run once 
- any files that it see that have not been ran yet it will run now in order 
- Basic rule : each logical change gets it own migration. never edit one after it has run anywhere 

## Spring Data JPA
- Spring library that writes your repository code for you 
- You make a interface and it extends JpaRepository 
- This allows it to automatically have save, find, delete, etc without writting the logic for it (SQL code & Java opening connections and reading each column back into an object)

## JPA
- Set of rules for how java code save and loads objects in a database 
- It defines the annotations like @Entity, @Id, @ManyToOne
- @GeneratedValue(strategy = GenerationType.IDENTITY) : tells JPA that db will make the value. 
- for Entity tables use Protected constructor, it can only be called by subclasses and classes in same package and not made accidental
- We make a second construor non protected for our services to call to create venues, events etc.

## Data Flow 
- Service -> Repository (Spring Data JPA) -> Hibernate (JPA) -> HikariCP (Connection pool + Postgres Drivers) -> Popstgres

## DataSource 
- DataSource : The object spring creates from the spring.datasource setting that hands out database connections to app

## HikariCP
- Opens a whole group of connections to the database at run time and when spring needs one it just gets it from here then it hands it back 
- much faster than trying to connect to db every time app needs a db connection 

## ddl-auto in (Hibernate)
- setting that tell Hibernate what it is allowed to do to database tables at start time
- none : Hibernate doesn't check tables at all at start 
- validate : Hibernate fixes nothing, if a table or column is missing app refuses to start and tell you which one 
- create or update : Hibernate fixes any mismatches itself, app will start even if tables are missing 

## open-in-view 
- Controls how long Hibernate session stays open during web request (session is needed to lazy load) 
- true (default) : stays open for whole request so lazt data can still load in the controller or while building the JSON, useful but runs hidden queries outside the service  
- false : not held open for the request, so in @Transactionhal methods it closes when the transactional ends, load lazy data there controllers only get the DTO's 
- using false : keeps queries in the service layer

## @ManyToOne and @JoinColumn: Linking Events to Venues
- When its calls eventRepository.save(event), Hibernate looks at Event class and sees the venue field
- from this it knows that the fields type is Venue and Venue has exactly one field marked @Id and @JoinColumn(name = "venue_id") says to put that value into row called "venue_id"
- It reads the id field from venue object it got and uses that number for venue_id column 
- To load and even it does this in reverse 
- To update the venue_id table in an event -> look up new venue -> set event this.venue to new venue -> when save is called Hibernate will see the event venue is now different and will update the row itself. 

## Postgres
- GENERATED ALWAYS AS IDENTITY : makes Postgres give ids in increasing order by itself 
- DOUBLE PRECISION : decimal number with 15 digits of accuracy can be used for map location 
- btree : an index that lets Postgres look up values in a row wihtout going through the whole table 
- TIMESTAMPTZ : stores one exact moment in time (Postgres uses UTC internally) which startsAt already uses, avoid using plain TIMESTAMP which stores clock reading with no timezones 

## psql
- start with "docker compose exec postgres psql -U tixdub -d tixdub"
- \dt : lists the tables in db 
- \d events : describes one table, columns, types, rules indexes, fk 

## EventRepository
- It extends JpaRepository<Event, Long>, Event -> type of object repo will deal with, Long -> Type of the ID (PK) of the object 
- by extending JpaRepo it already has alot of methods like save, findById, findAll, deleteById, etc. 
- getById() : returns a Optional<Event> which means we can use .orElseThrow() chained after it which will throw if event is empty 

## Bean Validation
- @NotNull : Must not be null. Empty or Blank text still passes, used for numbers, dates, ID's and objects
- @NotEmpty : Must not be null or empty. Spaces still pass. used for lists, sets, maps, arrays
- @NotBank : Must not be null, empty or whitespace only. String only used on user typed text like names or titles 

## Event and Venue Service 
- EventService needs to access the Venue Repository to create an event so its get VenueService injected as a bean rather than accessing Venue Repo by itself. we also must make a entityGetById method in VenueService. 
- @Transactional : is used on top of the update method -> makes all db work in a method run as one execution, either all works or all fails and gets undone. because of this there is no need for a save() at end of update method. 
- @Transactional(readOnly = true) : is used on methods that read only from the database to make all these reads one Transactional step 
- save() & delte() have Transactional build in so there is no need to add @Transactional on method since they only touch db at the save / delete line which has it already 

## Event Object 
- Updating Event : instead of setters there is one method called update that will allow updates to existing event objects
- While updating we use @Transactional and for updating remaining we do the maths in event update method and throw exception if its invalid
- Note : @Transactional update only works on object all ready created so cant use on a new Event 

## Venue DTO
- Uses Bean validation like '@NotNull'
- VenueRequest uses primitive double for lat/lng -> db columns are NOT NULL so never null
- CreateVenueRequest uses Double + @NotNull so a missing field gives a 400, not 0.0 
- General rule : boxed types when "missing" is a possible state that needs to be detected, Primitive when it isn't

## Paging 
- Paging : sends all events as chunks instead of all at once, client picks chunks in URL after '?'
- /api/events?page=0&size=20&sort=startsAt -> broken down below 
  - page=0 : which chunk counting from 0
  - size=20 : how many events per chunk
  - startsAt : which field to order by before splitting into chunks 
- Page<EventResponse> : it holds one chunk of events + details on the whole set (total No. events / pages), 
- List<EventResponse> only holds items 

- Controller reads page, size and sort from the URL -> passes to Service 
- Service passes them to Repository -> database returns only that chunk
- Service converts each event to an EventResponse 

- Spring has object called Pageable that carries those three values together (page, size, sort), its the request and Page<EventResponse> is the result 
- If a controllers parameters request a pageable you dont need to build it yourself, Spring creates it from page, size, sort in the query String
- Page<EventResponse> Vs List<EventResponse> : List holds only the events, Page holds events plus details about the page 

- Used a custom DTO for EventPageResponse to allow complete control over what client sees and prevent them from getting info they shouldn't have, Spring doesn't guarantee the shape the JSON shape of its own Page object, So this DTO stops an upgrade from changing the API
- Sorting : sort by starts at, if there is a tie use id as tiebreaker since it's never the same across events 

- Creating new Pageable : in eventService have to create a new pageable to add the extra sort for id as tiebreaker, pageable constructor is protected so we use PageRequest.of() to create a new one and pass in values from old one plus extra sort

## URL 
- /api/books/3?lang=en&format=pdf
- Path : anything before the '?' -> "/api/books/3"
- Query String : anything after the '?' -> "lang=en&format=pdf"

## Controller Input values 
- The Path : @PathVariable Long Id -> "/api/events/3"
- The JSON Body : @RequestBody CreateEventRequest request ->  { "name": ... }
- The Query String :  @RequestParam String city -> ?city=Dublin

## Event Date Filtering (getAll)

  ### Filtering Controller
  - To add filters for time and city to event getAll() we add (String city, LocalDate startsFrom, LocalDate startsTo) to eventController and pass them into eventService aswell, In controller they get @RequestParam(required = false) and two dates get @DateTimeFormat(iso = ...)
  - @RequestParam(required = false) : controls whether the client must send the query parameter, if an optional one is missing it defaults to null
  - @DateTimeFormat : tells Spring what format to expect when it converts text from request into date format e.g.  DateTimeFormat.ISO.DATE -> 2026-12-05

  ### Filtering Service
  - In service, we create the Page<Event> first and leave it blank
  - then we check if the city parameter was null, if its null we fill Page<Event> with the event repo method that only filters by dates, if it has a value then we have a if block that fill the page with the Method that filters by City and dates instead
  - This can also be done with StringUtils.hasText() which just check if a String has valid text that isnt blank or whitespace only
  - Note : for this endpoint a blank city string will just return all events instead of treating it as a actual city
  - For filtering date is passed in a 'LocalDate' however startsAt is an 'Instant'
  - Add a constant ZoneId to event services set to = ZoneId.of("Europe/Dublin")
  - Inside the getAll() method create two local Instant variables for from & toExclusive
  - These Instants store the LocalDate as Instant with the line "startsFrom.atStartOfDay(EVENT_ZONE).toInstant();" or null if para was null
  - StartOfDay() : with no arguments gives LocalDateTime: 2026-07-01T00:00. -> This is midnight, but it gives no location.
  - To get an Instant from StartOfDay() we pass it in the constant 'ZoneId' which is set to Dublin.
  - ZoneId.of("Europe/Dublin") looks up Dublin's rules (including daylight saving) in the JDK's tz database. A wrong ID throws at startup.
  - We use plusDays(1) on toExclusive to move it one day forward before we convert to Instant, If we didnt search with same day for start and end would show no results.
  - Sentinel Value : stand in value that makes a condition always true. Used here so an absent filter matches everything

  ### Filtering Repository
  - for custom filter we have to make custom JPA methods, for these methods signatures spring has keyword that you use in the method name, for example "findByVenueCityIgnoreCase"  means it will find a event using the city field in venue.  it will ignore upper case and lower case difference in the city string.
  - Derived method : method that Spring Data translates into fixed SQL. e.g. "List<Event> findByVenueCityIgnoreCase(String city);" The method has no body so you cant add extra logic inside it. if you pass null Spring dosent skip condition it will just call the SQL using null as it value.
  - Query Keywords : words like 'GreaterThanEqual', 'LessThan', 'And' in a derived method name. -> Spring Data turns them into where clauses automatically
  - Derived Method Mapping : in the example 'findByVenueCityIgnoreCaseAndStartsAtGreaterThanEqualAndStartsAtLessThan' it takes in the parameters (String City, Instant from, Instant toExclusive) The method name holds only the properties and conditions and the parameters give only the values. To map this each block in the name before an 'And' shows up is mapped to the next parameter so
      -  VenueCityIgnoreCase --(==)-> 1st param: 'city'
      -  StartsAtGreaterThanEqual  --(>=)-> 2nd param: 'from'
      -  StartsAtLessThan --(<)-> 3rd param 'toExclusive'
  - Event Repo has two methods for get all. one with a city and one without. This is allowed as the dates always have to have a value. This avoids using one method for each of the 8 filter combinations
  - @Query : is the alternative to Derived methods -> write the SQL directly in the repo method. Used when a name would be to long or can't express what you need.
 

