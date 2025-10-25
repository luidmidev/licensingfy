export interface Option<T> {
  value: T;
  label: string;
}

export interface CommonOption extends Option<string> {
  [key: string]: string | boolean | undefined
}

export interface EnumMatch<V> {
  [k: string]: V;
}


export interface Auditable {
  createdBy?: string;
  createdDate: string;
  lastModifiedBy?: string;
  lastModifiedDate: string;
}
