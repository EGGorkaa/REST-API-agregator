package ru.course.aggregator.cli;

import ru.course.aggregator.model.AggregatedRecord;
import ru.course.aggregator.service.AggregationService;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class CliApplication {
    private final AggregationService service;
    public CliApplication(AggregationService service) { this.service=service; }

    public void run(String[] args) throws Exception {
        if(args.length==0||args[0].equalsIgnoreCase("help")||args[0].equals("--help")){help();return;}
        String command=args[0].toLowerCase(); Map<String,String> p=parse(args);
        String format=required(p,"format").toLowerCase(); Path file=Path.of(required(p,"file"));
        if(command.equals("fetch")) {
            List<String> apis=Arrays.stream(p.getOrDefault("apis","weather,crypto,geo").split(","))
                    .map(String::trim).filter(s->!s.isBlank()).collect(Collectors.toList());
            String mode=p.getOrDefault("mode","create").toLowerCase();
            if(!mode.equals("create")&&!mode.equals("append"))throw new IllegalArgumentException("--mode: create или append");
            service.fetch(apis,format,mode,file,p);
        } else if(command.equals("read")) {
            List<AggregatedRecord> records=service.read(format,file); String api=p.get("api");
            if(api!=null) records=records.stream().filter(r->r.source().equalsIgnoreCase(api)).toList();
            System.out.println("Прочитано записей: "+records.size());
            for(AggregatedRecord r:records) System.out.printf("[%s] %s | %s %s | %s | %s%n",
                    r.source(),r.title(),r.value(),r.unit(),r.description(),r.fetchedAt());
        } else throw new IllegalArgumentException("Неизвестная команда: "+command);
    }
    private Map<String,String> parse(String[] args) {
        Map<String,String> p=new LinkedHashMap<>();
        for(int i=1;i<args.length;i++) {
            String k=args[i]; if(!k.startsWith("--"))throw new IllegalArgumentException("Ожидался параметр --...");
            if(i+1>=args.length||args[i+1].startsWith("--"))throw new IllegalArgumentException("Нет значения у "+k);
            p.put(k.substring(2).toLowerCase(),args[++i]);
        } return p;
    }
    private String required(Map<String,String> p,String key) {
        String v=p.get(key); if(v==null||v.isBlank())throw new IllegalArgumentException("Укажите --"+key); return v;
    }
    private void help() {
        System.out.println("REST Data Aggregator — этап 1\\n"
          +"fetch --apis weather,crypto,geo --format json|csv --mode create|append --file путь\\n"
          +"read --format json|csv --file путь [--api weather|crypto|geo]\\n"
          +"Дополнительно: --latitude 55.75 --longitude 37.61 --currency usd --coins bitcoin,ethereum --query Berlin");
    }
}
