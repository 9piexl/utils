package local.p9x.Util;



import local.p9x.Interface.I18n;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.builder.*;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.StringResourceModel;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.MissingResourceException;
import java.util.Objects;

public class ObjectUtil {

    public static <T> DiffResult<T> ObjectDiffBuilder(T first, T second) {
        return new ReflectionDiffBuilder<T>(first, second, ToStringStyle.SHORT_PREFIX_STYLE).build();
    }

    public static <T> DiffResult<T> ObjectDiffBuilder(T first, T second, ToStringStyle style) {
        return new ReflectionDiffBuilder<T>(first, second, style).build();
    }


    public static <T> String ObjectDiffString(T first, T second, ToStringStyle style) {
        DiffResult<T> diffResult = ObjectDiffBuilder(first, second, style);
        StringBuilder diffString = new StringBuilder();
        String tmp = "[%s]: %s -> %s";
        if (!diffResult.getDiffs().isEmpty()) {
            for (Diff node : diffResult.getDiffs()) {
                diffString.append(String.format(tmp, getI18nFieldName(first, node), node.getLeft(), node.getRight()));
                // diffString.append(node.getFieldName() + ":" + node.getLeft() + " -> " + node.getRight());
                diffString.append("\n");
            }
        } else {
            // diffString.append("The two BudgetItem objects are identical.");
            diffString.append("");
        }
        return diffString.toString();
    }

    public static <T> String ObjectDiffString(T first, T second) {
        return ObjectDiffString(first, second, ToStringStyle.SHORT_PREFIX_STYLE);
    }



    public static <T> Boolean ObjectEqual(T object1, T object2) {

        if (object1 == null && object2 != null) {
            return false;
        }

        if (object1 != null && object2 == null) {
            return false;
        }


        assert object1 != null;
        if (!(object1.getClass().equals(object2.getClass()))) {
            return false;
        }

        Field[] fields
                = object1.getClass().getDeclaredFields();
        for (Field value : fields) {

            try {
                Field field = object1.getClass().getDeclaredField(value.getName());
                field.setAccessible(true);

                //skip check for transient fields
                if (field.getAnnotationsByType(DiffExclude.class).length >= 1) {
                    continue;
                }

                if (field.get(object1) == null && field.get(object2) == null) {

                } else {
                    //bypass for lazy load
                    if (org.hibernate.Hibernate.isInitialized(field.get(object1))) {
                        if (field.get(object1) == null && field.get(object2) != null) {
                            return false;
                        }
                        if (!field.get(object1).equals(field.get(object2))) {
                            return false;
                        }
                    }
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                e.printStackTrace();
                return false;
            }

        }
        return true;
    }


    public static <T> int ObjectHash(T object) {

        List<Object> values = new ArrayList<>();
        Field[] fields = object.getClass().getDeclaredFields();
        for (Field value : fields) {
            try {
                Field field = object.getClass().getDeclaredField(value.getName());
                field.setAccessible(true);
                if (field.getAnnotationsByType(DiffExclude.class).length == 0) {
                    values.add(field.get(object));
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return Objects.hash(values.toArray());
    }
/*
    public static <T> int ObjectHashWithoutFields(T object, String... args) {


        List<Object> values = new ArrayList<>();
        Field[] fields = object.getClass().getDeclaredFields();
        for (Field value : fields) {
            try {
                Field field = object.getClass().getDeclaredField(value.getName());
                field.setAccessible(true);
                if (field.getAnnotationsByType(DiffExclude.class).length == 0) {
                    if(!Arrays.stream(args).anyMatch(x->x.equals(value.getName()))){
                        values.add(field.get(object));
                    }
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return Objects.hash(values.toArray());
    }*/

    public static <T> String getI18nFieldName(T first, Diff node) {
        return getI18nFieldName(first, node.getFieldName());
    }

    public static <T> String getI18nFieldName(T first, String fieldName) {
        Field field = null;
        try {
            field = first.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            if (field.getAnnotationsByType(I18n.class).length == 1) {
                return new StringResourceModel(field.getAnnotationsByType(I18n.class)[0].i18nName()).getObject();
            } else {
                return new StringResourceModel(fieldName).getObject();
            }
        } catch (MissingResourceException | NoSuchFieldException e) {
            return fieldName;
        }
    }

    public static <T> T cloneNewObject(T object) {
        T newObject = null;
        try {
            newObject = (T) object.getClass().newInstance();
            BeanUtils.copyProperties(newObject, object);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            e.getStackTrace();
        }
        return newObject;
    }

    public static <T> T cloneNewObject(IModel<T> model) {
        T newObject = null;
        try {
            newObject = (T) model.getObject().getClass().newInstance();
            BeanUtils.copyProperties(newObject, model.getObject());
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            e.getStackTrace();
        }
        return newObject;
    }

}
