package motyrev.interfaces;

import motyrev.objects.Works;

public interface WorksBook {

    //добавить запись
    void add(Works work);

    //удалить запись
    void delete(Works work);

}
