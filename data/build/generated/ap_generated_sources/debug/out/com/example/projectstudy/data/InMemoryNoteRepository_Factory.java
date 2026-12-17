package com.example.projectstudy.data;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class InMemoryNoteRepository_Factory implements Factory<InMemoryNoteRepository> {
  @Override
  public InMemoryNoteRepository get() {
    return newInstance();
  }

  public static InMemoryNoteRepository_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static InMemoryNoteRepository newInstance() {
    return new InMemoryNoteRepository();
  }

  private static final class InstanceHolder {
    static final InMemoryNoteRepository_Factory INSTANCE = new InMemoryNoteRepository_Factory();
  }
}
